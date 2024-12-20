package com.mutualFund.ltcg_calculator.models.Zerodha;

import java.util.List;

@lombok.Data
public class Data {
    String state;
    List<Result> result;
    Pagination pagination;
}
