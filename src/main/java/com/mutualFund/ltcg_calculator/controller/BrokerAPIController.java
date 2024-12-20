package com.mutualFund.ltcg_calculator.controller;


import com.mutualFund.ltcg_calculator.models.Zerodha.LtcgTaxResponse;
import com.mutualFund.ltcg_calculator.service.BrokerAPIService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Map;

@RestController
public class BrokerAPIController {

    private final BrokerAPIService brokerAPIService;

    public BrokerAPIController(BrokerAPIService brokerAPIService) {
        this.brokerAPIService = brokerAPIService;
    }



    @GetMapping(value = "/api/v1/getMfDetails", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public LtcgTaxResponse getMFDetails(@RequestHeader(required = false) Map<String, String> headers)  throws IOException {
        System.out.println(headers.get("fromdate"));
        LtcgTaxResponse responseBody = brokerAPIService.fetchReportDetails(headers.get("fromdate"), headers.get("todate"));
//        responseBody.stream().map(Result::getIsin).collect().t
//        calculateNav.getCurrentNavDetails(responseBody)
        return responseBody;
    }



}
