package com.mutualFund.ltcg_calculator.models.Zerodha.tax;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TaxResult {

    @JsonProperty("EQ")
    private EquityDetails eq;

    @JsonProperty("MF")
    private MutualFundDetails mf;
}
