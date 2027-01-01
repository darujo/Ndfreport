package ru.daru_jo.model;

import ru.daru_jo.type.OperationType;

import java.time.LocalDate;

public class ExpenditureModel extends MovementModel {
    public ExpenditureModel(OperationType operationType, LocalDate timestamp, Double price, Double quantity, String currencyName, String code, String typeOf, Double amountInCur) {
        super(operationType, timestamp, price, quantity, currencyName, code, typeOf, amountInCur);
    }
    public ExpenditureModel(OperationType operationType, LocalDate timestamp, Double quantity, String currencyName, String code, String typeOf, Double amountInCur) {
        super(operationType, timestamp, null, quantity, currencyName, code, typeOf, -1 * amountInCur);
    }

    public ExpenditureModel(OperationType operationType, String code, Double amount) {
        super(operationType, code,  -1 * amount);
    }
}
