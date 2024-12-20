package com.mutualFund.ltcg_calculator.models.Zerodha.tax;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class EquityDetails {
    private BigDecimal charges;
    private BigDecimal intraday_profit;
    private BigDecimal intraday_turnover;
    private BigDecimal long_term_profit;
    private BigDecimal other_credits_and_debits;
    private BigDecimal short_term_profit;
}
