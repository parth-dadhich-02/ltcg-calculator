package com.mutualFund.ltcg_calculator.Contants;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ApplicationConstants {

    public static String COOKIE = "cookie";

    public static String XCSRFTOKEN = "x-csrftoken";


    public static LocalDate getDateFromString(String passedDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // Adjust format as needed
        return LocalDate.parse(passedDate, formatter);
    }

    public static String getDateFromLocalDate(LocalDate localDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // Adjust format as needed
        return localDate.format(formatter);
    }


}
