package ru.daru_jo.model;

import java.time.LocalDate;

public interface CurrencyModel {
    String getCurrencyName();

    LocalDate getTimestamp();

    void setCurrencyCode(String numCode);

    void setCourse(Double valUnitRate);

    Double getAmountInCur();
    void setAmountInCur(Double amountInCur);

    void setAmount(Double amount);
}
