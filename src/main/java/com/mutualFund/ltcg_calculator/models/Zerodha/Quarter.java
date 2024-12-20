package com.mutualFund.ltcg_calculator.models.Zerodha;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.Year;
import java.time.format.DateTimeFormatter;

public enum Quarter {
    Q1, Q2, Q3, Q4;


    public static FYDetails getCurrentQuarterAndFY() {
        LocalDate currentdate = LocalDate.now();
        Year currentYear = Year.now();
        Year nextYear = currentYear.plusYears(1);
        String fy = currentYear + "_" + nextYear;

        Month currentMonth = currentdate.getMonth();

        Quarter[] monthToQuarter = {Q4, Q4, Q4, Q1, Q1, Q1, Q2, Q2, Q2, Q3, Q3, Q3};

        Quarter currentQuarter = monthToQuarter[currentMonth.getValue() - 1];


        System.out.println("Current date: "+currentdate + " Month: " + currentMonth
                + " currentQuarter " + currentQuarter + " fy: " + fy) ;
        return FYDetails.builder().quarter(currentQuarter).fy(fy).build();
    }




}
