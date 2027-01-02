package ru.daru_jo.model;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import ru.daru_jo.type.OperationType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
@Slf4j
public class RevenueModel extends MovementModel {
    @Getter
    private final List<ExpenditureModel> expenditureModelList = new ArrayList<>();
//    public RevenueModel(OperationType operationType, Timestamp timestamp, Double price, Double quantity, String currencyName, String code, String typeOf) {
//        super(operationType, timestamp, price, quantity, currencyName, code, typeOf, null);
//    }
    public RevenueModel(OperationType operationType, LocalDate timestamp, Double price, Double quantity, String currencyName, String code, String typeOf, Double amountInCur) {
        super(operationType, timestamp, price, quantity, currencyName, code, typeOf, amountInCur);
    }



    public synchronized void addExpenditure (ExpenditureModel  expenditureModel){
        expenditureModelList.add(expenditureModel);
    }
}
