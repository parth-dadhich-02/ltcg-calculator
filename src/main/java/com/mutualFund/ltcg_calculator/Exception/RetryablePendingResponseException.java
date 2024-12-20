package com.mutualFund.ltcg_calculator.Exception;

public class RetryablePendingResponseException extends RuntimeException {
    public RetryablePendingResponseException(String message) {
        super(message);
    }
}
