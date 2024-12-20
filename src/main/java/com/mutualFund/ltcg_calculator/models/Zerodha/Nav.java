package com.mutualFund.ltcg_calculator.models.Zerodha;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class Nav {

    BigDecimal nav;

    @JsonProperty("date")
    String navDate;
}
