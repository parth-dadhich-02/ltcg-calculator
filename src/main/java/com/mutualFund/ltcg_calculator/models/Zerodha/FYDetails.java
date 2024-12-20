package com.mutualFund.ltcg_calculator.models.Zerodha;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FYDetails {
    Quarter quarter;
    String fy;
}
