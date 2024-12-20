package com.mutualFund.ltcg_calculator.models.Zerodha.tax;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MutualFundDetails {
    private BigDecimal charges;
    private  BigDecimal debt_long_term_profit;
    private  BigDecimal debt_short_term_profit;
    private BigDecimal equity_long_term_profit;
    private BigDecimal equity_short_term_profit;
    private BigDecimal new_debt_policy_profit;
    private BigDecimal other_credits_and_debits;

}
