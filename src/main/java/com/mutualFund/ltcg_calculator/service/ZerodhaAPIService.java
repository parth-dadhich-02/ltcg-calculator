package com.mutualFund.ltcg_calculator.service;


import com.mutualFund.ltcg_calculator.Repository.ExitLoadRepository;
import com.mutualFund.ltcg_calculator.models.Zerodha.*;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.mutualFund.ltcg_calculator.Contants.ApplicationConstants.getDateFromLocalDate;
import static com.mutualFund.ltcg_calculator.Contants.ApplicationConstants.getDateFromString;
import static java.util.stream.Collectors.groupingBy;

@Service
public class ZerodhaAPIService implements BrokerAPIService {



    private final ExitLoadRepository exitLoadRepository;


    private final EndpointServiceRetry endpointServiceRetry;


    public ZerodhaAPIService(EndpointServiceRetry endpointServiceRetry, ExitLoadRepository exitLoadRepository) {
        this.endpointServiceRetry = endpointServiceRetry;
        this.exitLoadRepository = exitLoadRepository;
    }



    @Override
    public LtcgTaxResponse fetchReportDetails(String fromDate) throws IOException {

        LocalDate currentDate = LocalDate.now();
        String toDate = getDateFromLocalDate(currentDate);

        ZerodhaAPIResponse response  = endpointServiceRetry.callZerodhaAPI(fromDate, toDate, 1);
        int totalPages = response.getData().getPagination().getTotal_pages();

        List<Result> results = new ArrayList<>();
        System.out.println("Total Page Fetched "+ totalPages);

        // Fetching Remaining n pages , Right now fetching all pages since dont want to add previous response due to completable future

        CompletableFuture<List<ZerodhaAPIResponse>> remainingPagesDetails =
                fetchRemainingAllPages(totalPages,  fromDate, toDate);

        CompletableFuture<List<Result>> totalResult =  remainingPagesDetails
                .thenApply(zerodhaAPIResponses -> zerodhaAPIResponses.stream()
                .flatMap(zerodhaAPIResponse -> zerodhaAPIResponse.getData()
                .getResult().stream()).collect(Collectors.toList()));


        try {
            results =  totalResult.get();
        } catch (Exception e) {
            System.out.println("Failed in getting totalResult ");
            throw new RuntimeException("Failed in getting totalResult");
        }


        //Currently for mutual fund only segment


        Map<String, List<Result>> groupedResult = calculateMFAggregatedBuyUnits(results);

        BigDecimal pAndLValue = ProfitLossService.getpAndLValue();

        return calculateRedeemDetails(groupedResult, pAndLValue);


    }

    private  Map<String, List<Result>> calculateMFAggregatedBuyUnits(List<Result> results) {

        Map<String, List<Result>> groupedResult =   results.stream().distinct()
                .filter(result -> result.getSegment().equalsIgnoreCase("MF"))
                .collect(groupingBy(Result::getIsin));

        Iterator<Map.Entry<String , List<Result>>> iterator =  groupedResult.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<String, List<Result>> mfDetails = iterator.next();

            BigDecimal remainingSoldQuantity = mfDetails.getValue().stream()
                    .filter(filterFundByBuyAndSell("sell")).map(Result::getQuantity)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            System.out.println("Total Units Sold: " + remainingSoldQuantity);

            if(remainingSoldQuantity.compareTo(BigDecimal.ZERO) <=0 )
                continue;


            List<Result> mfBought = mfDetails.getValue().stream().filter(filterFundByBuyAndSell("buy")).toList();


            PriorityQueue<Result> boughtQueue = new PriorityQueue<>(Comparator.comparing(Result::getTrade_date));

            boughtQueue.addAll(mfBought);

            while (!boughtQueue.isEmpty() && remainingSoldQuantity.compareTo(BigDecimal.ZERO) > 0) {
                Result buyResult = boughtQueue.poll();  // Retrieves and removes the first element (smallest trade_date)

                // If the quantity can be fully redeemed, remove it
                if (buyResult.getQuantity().compareTo(remainingSoldQuantity) <= 0) {
                    remainingSoldQuantity = remainingSoldQuantity.subtract(buyResult.getQuantity());
                    System.out.println("Fully redeemed: " + buyResult);
                } else {
                    // Partially redeem the current buy
                    BigDecimal newQuantity = buyResult.getQuantity().subtract(remainingSoldQuantity);

                    buyResult.setQuantity(newQuantity);

                    remainingSoldQuantity = BigDecimal.ZERO; // All sold quantity redeemed
                    // Re-insert the partially redeemed buy back into the queue
                    boughtQueue.add(buyResult);
                    System.out.println("Partially redeemed: " + buyResult);
                }
            }

            List<Result> sortedBuyList = new ArrayList<>(boughtQueue);
            if (sortedBuyList.isEmpty()) {
                iterator.remove();
            } else {
                mfDetails.setValue(sortedBuyList);
            }
        }
        return groupedResult;
    }

    private LtcgTaxResponse calculateRedeemDetails(Map<String, List<Result>> groupedResult, BigDecimal pAndLValue) throws IOException {
        AtomicReference<BigDecimal> remainingValue = new AtomicReference<>(pAndLValue);
        List<RedeemDetails> redeemDetails = new ArrayList<>();


        LocalDateTime currentTime = LocalDateTime.now();
        StringBuilder message = new StringBuilder();

        for (Map.Entry<String, List<Result>> currentVal : groupedResult.entrySet()) {

            if (remainingValue.get().compareTo(BigDecimal.ZERO) <= 0) {
                break;  // Exit if no more value to redeem
            }

            String currentIsin = currentVal.getKey();

            String mfName = currentVal.getValue().stream()
                    .map(Result::getTradingsymbol).toList().get(0);


            NavDetails currentNavDetails = endpointServiceRetry.kuveraServiceCall(currentIsin).get(0);
            BigDecimal currentNav = currentNavDetails.getNav().getNav();
            String currentNavDate = currentNavDetails.getNav().getNavDate();

            Optional<String> exitLoadYearOptional = exitLoadRepository.findExitLoadDetails(currentIsin);
            if(exitLoadYearOptional.isEmpty()){
                System.out.println("Exit Load value not found " + currentIsin);
                message.append(" ").append(mfName).append(" ISIN ").append(currentIsin).append(" Exit load not found. ");
                continue;
            }


            String exitLoadValue = exitLoadYearOptional.get();
            System.out.println("Exit load " + exitLoadValue + " for mutual fund name:  " + mfName);

            List<Result> sortedCurrentMutualFundResult = currentVal.getValue().stream()
                    .filter(isAllowedForRedemption(exitLoadValue, currentNavDate))
                    .sorted(Comparator.comparing(Result::getTrade_date))
                    .toList();;

            BigDecimal totalRedeemedQuantity = BigDecimal.ZERO;
            BigDecimal totalRedemptionValue = BigDecimal.ZERO;


            for (Result currentMf : sortedCurrentMutualFundResult) {
                if (remainingValue.get().compareTo(BigDecimal.ZERO) <= 0) {

                    break;  // Exit if no more value to redeem
                }

                // Check if redemption is allowed based on exit load period

                BigDecimal boughtNav = currentMf.getPrice(); // Assuming the bought price is the price at the time of purchase
                BigDecimal quantity = currentMf.getQuantity();
                BigDecimal redemptionValue = (currentNav.subtract(boughtNav)).multiply(quantity);



                // Redeem logic: If total redemption value is within the remaining value, redeem it
                if (redemptionValue.compareTo(remainingValue.get()) <= 0) {

                    remainingValue.set(remainingValue.get().subtract(redemptionValue)); // Update remaining value
                    totalRedeemedQuantity = add(totalRedeemedQuantity, quantity);
                    totalRedemptionValue = add(totalRedemptionValue, redemptionValue);

                    System.out.println("Eligible " + redemptionValue + " from ISIN " + currentMf.getIsin() + " Quantity " + quantity);
                } else {
                    // If redemption exceeds the remaining value, redeem only the maximum possible

                    BigDecimal maxRedeemableQuantity = remainingValue.get()
                            .divide(currentNav.subtract(boughtNav), 2, BigDecimal.ROUND_DOWN);

                    BigDecimal partialRedemptionValue = currentNav.subtract(boughtNav).multiply(maxRedeemableQuantity);

                    totalRedeemedQuantity = add(totalRedeemedQuantity, maxRedeemableQuantity);
                    totalRedemptionValue = add(totalRedemptionValue, partialRedemptionValue);

                    remainingValue.set(remainingValue.get().subtract(partialRedemptionValue)); // Update remaining value
                    System.out.println("Remaining Eligible " + redemptionValue + " from ISIN " + currentMf.getIsin() + " Quantity " + quantity);
                    break;
                }
            }
            System.out.println("Allowed Redeeming " + totalRedemptionValue + " ISIN: " + currentIsin  +  " from MF " +mfName + " Quantity " + totalRedeemedQuantity);

            redeemDetails.add(RedeemDetails.builder()
                    .isin(currentIsin)
                    .currentFundNav(currentNav)
                    .fundName(mfName)
                    .lastUpdatedNavDate(currentNavDate)
                    .quantityUnitsToBeRedeemedSafely(totalRedeemedQuantity)
                    .totalRedemptionValue(totalRedemptionValue).build());
        }

        return LtcgTaxResponse.builder()
                .redeemDetails(redeemDetails)
                .message(message.toString())
                .requestTs(currentTime)
                .eligibleLTCGValue(pAndLValue)
                .build();

    }

    private BigDecimal add(BigDecimal original, BigDecimal valueToAdd) {
        return original.add(valueToAdd);
    }




    private  static Predicate<Result> isAllowedForRedemption(String exitLoadValue, String navDate) {
        return result -> {

            LocalDate tradeDate = getDateFromString(result.getTrade_date());
            LocalDate currentNavDate = getDateFromString(navDate);

            int exitLoadYears = Integer.parseInt(exitLoadValue);

            // Calculate the permissible date (current date based on nav - exitLoadYears)
            LocalDate permissibleDate = currentNavDate.minusYears(exitLoadYears);

            // Compare the trade date with permissibleDate
            return tradeDate.isBefore(permissibleDate) || tradeDate.isEqual(permissibleDate);
        };
    }


    private static Predicate<Result> filterFundByBuyAndSell(String action) {
        return result -> result.getTrade_type().equalsIgnoreCase(action);
    }

    private CompletableFuture<List<ZerodhaAPIResponse>> fetchRemainingAllPages(int totalPages, String fromDate, String toDate) {
        // Create a fixed thread pool to handle the asynchronous requests
        ExecutorService executorService = Executors.newFixedThreadPool(10);  // Use a thread pool of 10 threads
        List<CompletableFuture<ZerodhaAPIResponse>> pageRequests = new ArrayList<>();


        // Add each page fetch request as a CompletableFuture
        for (int page = 1; page <= totalPages; page++) {
            int finalPage = page;
            CompletableFuture<ZerodhaAPIResponse> pageRequest = CompletableFuture.supplyAsync(() ->
                    endpointServiceRetry.callZerodhaAPI(fromDate, toDate, finalPage), executorService);
            pageRequests.add(pageRequest);
        }

        // Combine all the futures into a list and return the result when all are completed
        return CompletableFuture.allOf(pageRequests.toArray(new CompletableFuture[0]))
                .thenApply(v -> pageRequests.stream()
                        .map(CompletableFuture::join) // Collect all the results
                        .collect(Collectors.toList()));
    }





}
