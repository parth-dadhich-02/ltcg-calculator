package com.mutualFund.ltcg_calculator.models.Zerodha;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mutualFund.ltcg_calculator.models.Zerodha.tax.EquityDetails;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class NavDetails {

        @JsonProperty("nav")
        private Nav nav;
}
