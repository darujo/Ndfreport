package ru.daru_jo.service.pars;

import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Getter
public class Fees {
    private final String code;
    private final LocalDate date;
    private final String currency;
    List<Double> doubleList = new ArrayList<>();

    public Fees(String code, LocalDate date, double amount, String currency) {
        this.code = code;
        this.date = date;

        this.currency = currency;
        addAmount(amount);
    }

    public void addAmount(double amount){
        doubleList.add(amount);
    }
    public Double getAmount(){
        AtomicReference<Double> am = new AtomicReference<>(0.0);
        doubleList.forEach(aDouble -> am.set(am.get() + aDouble));
        return am.get();
    }

}
