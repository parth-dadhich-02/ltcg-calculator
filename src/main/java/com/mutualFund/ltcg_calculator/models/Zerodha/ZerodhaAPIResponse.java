package com.mutualFund.ltcg_calculator.models.Zerodha;

import lombok.Builder;

import java.util.List;
@lombok.Data
@Builder
public class ZerodhaAPIResponse {

    //Make this status as ENUM
    String status;
    Data data;

}
