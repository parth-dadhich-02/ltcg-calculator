package com.mutualFund.ltcg_calculator.models.Zerodha;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


@Data
@Builder
public class LtcgTaxResponse {
    private List<RedeemDetails> redeemDetails;
    private LocalDateTime requestTs;
    private String message;
    private BigDecimal eligibleLTCGValue;
}
