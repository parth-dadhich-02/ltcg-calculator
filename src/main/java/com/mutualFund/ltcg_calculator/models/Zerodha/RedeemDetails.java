package com.mutualFund.ltcg_calculator.models.Zerodha;


import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
public class RedeemDetails {
    private String isin;
    private String fundName;
    private BigDecimal currentFundNav;
    private String lastUpdatedNavDate;
    private BigDecimal quantityUnitsToBeRedeemedSafely;
    private BigDecimal totalRedemptionValue;
}
