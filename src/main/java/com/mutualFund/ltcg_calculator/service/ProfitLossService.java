package com.mutualFund.ltcg_calculator.service;

import com.mutualFund.ltcg_calculator.models.Zerodha.FYDetails;
import com.mutualFund.ltcg_calculator.models.Zerodha.Quarter;
import com.mutualFund.ltcg_calculator.models.Zerodha.tax.ZerodhaTaxResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

@Configuration
public class ProfitLossService implements ApplicationListener<ApplicationReadyEvent> {

    private static BigDecimal pAndLValue;

    @Value("${zerodha.taxP&LUrl}")
    private String zerodhaTaxUrl;

    @Value("${zerodha.cookie}")
    private String cookie;

    @Value("${zerodha.x-csrftoken}")
    private String xCsrftoken;

    @Value("${tax.ltcgLimit}")
    private BigDecimal ltcgLimit;



    private final EndpointServiceRetry endpointServiceRetry;

    public ProfitLossService(EndpointServiceRetry endpointServiceRetry) {
        this.endpointServiceRetry = endpointServiceRetry;
    }

    public  static  BigDecimal getpAndLValue() {
        return pAndLValue;
    }



    @Override
    public void onApplicationEvent(ApplicationReadyEvent applicationReadyEvent) {
        callingZerodhaForProfitAndLossStatement();

    }



    public void callingZerodhaForProfitAndLossStatement() {
        FYDetails currentQuarter = Quarter.getCurrentQuarterAndFY();
        ZerodhaTaxResponse taxResponse = endpointServiceRetry
                .callZerodhaTaxAPI(Quarter.Q1, currentQuarter.getQuarter(), currentQuarter.getFy());

        BigDecimal mfLtcg = taxResponse.getData().getResult().getMf().getEquity_long_term_profit();
        BigDecimal eqLtcg = taxResponse.getData().getResult().getEq().getLong_term_profit();

        BigDecimal pAndLValueFromZerodha = mfLtcg.add(eqLtcg);

        pAndLValue = ltcgLimit.subtract(pAndLValueFromZerodha);

        System.out.println("Final P&L value Remaining "+ pAndLValue);

    }





}
