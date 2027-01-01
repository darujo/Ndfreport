package ru.daru_jo.entity;

import java.time.LocalDate;

public interface Movement {
    String getCategory();
    String getType();
    String getCompanyName();

    LocalDate getTimestamp();

    Double getPrice();

    Double getQuantity();

    String getCurrencyName();

    Double getCommission();
    default Double getAmountInCur(){
        return null;
    }
}
