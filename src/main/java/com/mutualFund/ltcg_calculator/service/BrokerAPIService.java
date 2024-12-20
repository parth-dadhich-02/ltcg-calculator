package com.mutualFund.ltcg_calculator.service;

import com.mutualFund.ltcg_calculator.models.Zerodha.LtcgTaxResponse;
import com.mutualFund.ltcg_calculator.models.Zerodha.Result;
import com.mutualFund.ltcg_calculator.models.Zerodha.ZerodhaAPIResponse;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.util.List;

public interface BrokerAPIService {
    public LtcgTaxResponse fetchReportDetails(String fromDate, String toDate) throws IOException;
}
