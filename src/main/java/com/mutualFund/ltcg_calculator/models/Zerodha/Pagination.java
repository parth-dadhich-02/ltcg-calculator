package com.mutualFund.ltcg_calculator.models.Zerodha;

import lombok.Data;

@Data
public class Pagination {
    int page;
    int per_page;
    int total_pages;
    int total;
}
