package com.mutualFund.ltcg_calculator.models.Zerodha.tax;

@lombok.Data
public class ZerodhaTaxResponse {

        //Make this status as ENUM
        private String status;
        private TaxData data;
}
