package com.mutualFund.ltcg_calculator.models.Zerodha;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class Result {
    String trade_date;
    String trade_type;
    BigDecimal quantity;
    BigDecimal price;
    int strike;
    String order_id;
    String trade_id;
    String series;
    String exchange;
    String segment;
    String order_execution_time;
    String isin;
    String instrument_id;
    String instrument_type;
    String tradingsymbol;
    String expiry_date;
    String external_trade_type;
    String tag_ids;

}
