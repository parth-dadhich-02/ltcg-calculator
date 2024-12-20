package com.mutualFund.ltcg_calculator.models.Zerodha;


import lombok.Data;

import java.math.BigDecimal;

@Data
class RedemptionContext {
    private BigDecimal remainingValue;
    private BigDecimal totalRedemptionValue;
    private BigDecimal totalProfit;
    private BigDecimal totalQuantity;

    public RedemptionContext(BigDecimal remainingValue) {
        this.remainingValue = remainingValue;
        this.totalRedemptionValue = BigDecimal.ZERO;
        this.totalProfit = BigDecimal.ZERO;
        this.totalQuantity = BigDecimal.ZERO;
    }

    public boolean canRedeem(BigDecimal redemptionValue) {
        return remainingValue.compareTo(BigDecimal.ZERO) > 0 && remainingValue.compareTo(redemptionValue) >= 0;
    }

    public void updateValues(BigDecimal redemptionValue, BigDecimal profit, BigDecimal quantity) {
        this.totalRedemptionValue = this.totalRedemptionValue.add(redemptionValue);
        this.totalProfit = this.totalProfit.add(profit);
        this.totalQuantity = this.totalQuantity.add(quantity);
        this.remainingValue = this.remainingValue.subtract(redemptionValue);
    }
}
