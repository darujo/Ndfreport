package ru.daru_jo.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
public class DividendTaxModel implements CurrencyModel{
    private final String code;
    private final LocalDate timestamp;
    @Setter
    private Double amountInCur;
    private final String currencyName;
    @Setter
    private String currencyCode;
    @Setter
    private Double course;
    @Setter
    private Double amount;

    public DividendTaxModel(String code, LocalDate timestamp, Double amountInCur, String currencyName) {
        this.code = code;
        this.timestamp = timestamp;
        this.amountInCur = amountInCur;
        this.currencyName = currencyName;
    }
    private static DividendTaxModel empty;
    public static DividendTaxModel getEmpty (){
        if(empty == null){

            empty = new DividendTaxModel(null,null,0.0,null);
            empty.amount = 0.0;
        }
        return empty;
    }
}
