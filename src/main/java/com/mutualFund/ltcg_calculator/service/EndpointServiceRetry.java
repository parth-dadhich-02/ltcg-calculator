package com.mutualFund.ltcg_calculator.service;


import com.mutualFund.ltcg_calculator.Exception.RetryablePendingResponseException;
import com.mutualFund.ltcg_calculator.models.Zerodha.NavDetails;
import com.mutualFund.ltcg_calculator.models.Zerodha.Quarter;
import com.mutualFund.ltcg_calculator.models.Zerodha.ZerodhaAPIResponse;
import com.mutualFund.ltcg_calculator.models.Zerodha.tax.ZerodhaTaxResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static com.mutualFund.ltcg_calculator.Contants.ApplicationConstants.COOKIE;
import static com.mutualFund.ltcg_calculator.Contants.ApplicationConstants.XCSRFTOKEN;

@Service
public class EndpointServiceRetry {


    private final RestTemplate restTemplate;




    @Value("${zerodha.url}")
    private String zerodhaReportUrl;

    @Value("${zerodha.cookie}")
    private String cookie;

    @Value("${zerodha.x-csrftoken}")
    private String xCsrftoken;

    @Value("${kuvera.url}")
    private String kuveraEndpoint;

    @Value("${zerodha.taxP&LUrl}")
    private String zerodhaTaxUrl;


    public EndpointServiceRetry(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }


    public List<NavDetails> kuveraServiceCall(String isin)  {

        URI uriKuvera = UriComponentsBuilder.fromHttpUrl(kuveraEndpoint)
                .pathSegment(isin)
                .build().toUri();



        System.out.println("Initiating API Call Kuvera for " + isin);


        return Arrays.asList(Objects.requireNonNull(restTemplate.getForObject(uriKuvera, NavDetails[].class)));
    }


    @Retryable(retryFor = RetryablePendingResponseException.class, maxAttempts = 10, backoff = @Backoff(delay = 500))
    public ZerodhaAPIResponse callZerodhaAPI(String fromDate, String toDate, int page ) {


        HttpHeaders headers = new HttpHeaders();
        headers.add(COOKIE, cookie);
        headers.add(XCSRFTOKEN, xCsrftoken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);

        HttpEntity<String> entity = new HttpEntity<>(headers);


        URI uri = UriComponentsBuilder.fromHttpUrl(zerodhaReportUrl)
                .queryParam("segment", "MF")
                .queryParam("from_date", fromDate)
                .queryParam("to_date", toDate)
                .queryParam("page", page)
                .queryParam("sort_by", "order_execution_time")
                .queryParam("sort_desc", "true").build().toUri();



        System.out.println("Initiating API Call");
        ResponseEntity<ZerodhaAPIResponse> response = restTemplate.exchange(
                uri, HttpMethod.GET, entity, ZerodhaAPIResponse.class);

        if(response!=null && HttpStatus.OK.equals(response.getStatusCode())) {
            ZerodhaAPIResponse responseBody  = response.getBody();
            if(responseBody!=null && responseBody.getStatus()!=null && responseBody.getStatus().equalsIgnoreCase("success")) {

                if(responseBody.getData()!=null && responseBody.getData().getState()!=null) {
                    if("pending".equalsIgnoreCase(responseBody.getData().getState())) {
                        System.out.println("Retrying Since response is Pending");
                        throw new RetryablePendingResponseException("Retrying Since response is Pending");
                    }
                }
                return  response.getBody();
            }
            else {
                System.out.println("Response body is null");
                throw new RuntimeException("Response body is null");
            }
        }

        else {
            System.out.println("Status Code is not 200OK");
            throw new RuntimeException("Status Code is not 200 OK");
        }
    }

    @Recover
    private ZerodhaAPIResponse recover(RetryablePendingResponseException retryablePendingResponseException, String fromDate, String toDate, int page ) {
        System.out.println("All Attempts Failed for Page Fetching from Zerodha:  " + page);
        throw new RuntimeException("All Attempts Failed for Page Fetching from Zerodha:  " + page);
    }



    @Retryable(retryFor = RetryablePendingResponseException.class, maxAttempts = 10, backoff = @Backoff(delay = 500))
    public ZerodhaTaxResponse callZerodhaTaxAPI(Quarter fromQuarter, Quarter toQuarter, String fy) {


        HttpHeaders headers = new HttpHeaders();
        headers.add(COOKIE, cookie);
        headers.add(XCSRFTOKEN, xCsrftoken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);

        HttpEntity<String> entity = new HttpEntity<>(headers);


        URI uri = UriComponentsBuilder.fromHttpUrl(zerodhaTaxUrl)
                .queryParam("from_quarter", fromQuarter)
                .queryParam("to_quarter", toQuarter)
                .queryParam("fy", fy) .build().toUri();



        System.out.println("Initiating API Call for TAX");
        ResponseEntity<ZerodhaTaxResponse> response = restTemplate.exchange(
                uri, HttpMethod.GET, entity, ZerodhaTaxResponse.class);

        if(response!=null && HttpStatus.OK.equals(response.getStatusCode())) {
            ZerodhaTaxResponse responseBody  = response.getBody();
            if(responseBody!=null && responseBody.getStatus()!=null && responseBody.getStatus().equalsIgnoreCase("success")) {

                if(responseBody.getData()!=null && responseBody.getData().getState()!=null) {
                    if(!"success".equalsIgnoreCase(responseBody.getData().getState())) {
                        System.out.println("Retrying Since response is Pending");
                        throw new RetryablePendingResponseException("Retrying Since response is Pending");
                    }
                }
                return  response.getBody();
            }
            else {
                System.out.println("Response body is null");
                throw new RuntimeException("Response body is null");
            }
        }

        else {
            System.out.println("Status Code is not 200OK");
            throw new RuntimeException("Status Code is not 200 OK");
        }
    }

    @Recover
    private ZerodhaAPIResponse recoverTaxAPI(RetryablePendingResponseException retryablePendingResponseException, Quarter fromQuarter, Quarter toQuarter, String fy) {
        System.out.println("All Attempts Failed in recoverTaxAPI  fy : " + fy);
        throw new RuntimeException("All Attempts Failed in recoverTaxAPI  fy : " + fy);
    }



}
