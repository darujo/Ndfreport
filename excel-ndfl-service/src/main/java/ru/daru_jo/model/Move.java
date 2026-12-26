package ru.daru_jo.model;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Getter
public class Move {
    Map<String, Map<String, Map<String, Deal>>> mapDeal;
    double amount;

    public Move(Map<String, Map<String, Map<String, Deal>>> mapDeal, double amount) {
        this.mapDeal = mapDeal;
        this.amount = amount;
    }

    public void workExpenses(Map<String, List<ExpensesModel>> mapExpenses) {
        mapDeal.keySet().forEach(account -> {
            List<ExpensesModel> list = mapExpenses.computeIfAbsent(account, s-> new ArrayList<>());


            Map<String, Map<String, Deal>> mapDealAccount = mapDeal.get(account);
            if (mapDealAccount != null) {
                mapDealAccount.keySet().forEach(category -> {

                    Map<String, Deal> mapCompany =
                            mapDealAccount.get(category);
                    mapCompany.keySet()
                            .forEach(company ->
                                    mapCompany.get(company)
                                            .getExpenditureModelNotRevenueList()
                                            .forEach(
                                                    expenditureModel ->

                                                            list.add(new ExpensesModel(expenditureModel.getOperationType().getText() + " " + company, expenditureModel))));

                });
            }

        });

    }


}
