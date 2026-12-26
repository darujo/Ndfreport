package ru.daru_jo.model;

import lombok.Getter;
import lombok.Setter;
import ru.daru_jo.entity.DividendTax;
import ru.daru_jo.entity.Expenses;
import ru.daru_jo.entity.Percent;

import java.sql.Timestamp;

@Getter
public class ExpensesModel implements CurrencyModel {
    private final String description;
    private final Timestamp Timestamp;
    private final Double amountInCur;
    private final String currencyName;
    private final String typeOfCode;
    @Setter
    private String currencyCode;
    @Setter
    private Double course;
    @Setter
    private Double amount;

    public ExpensesModel(Expenses expenses) {
        this(expenses.getCode(), expenses.getDate(), expenses.getAmount(), expenses.getCurrency(), "");
    }

    public ExpensesModel(DividendTax dividendTax) {
        this("Дивиденд " + dividendTax.getCode(), dividendTax.getDate(), dividendTax.getAmount(), dividendTax.getCurrency(), "");
    }

    public ExpensesModel(Percent percent) {
        this("Процент " + percent.getCode(), percent.getDate(), percent.getAmount(), percent.getCurrency(), "");
    }

    public ExpensesModel(String name, ExpenditureModel expenses) {
        this(name, expenses.getTimestamp(), -1 * expenses.getAmountInCur(), expenses.getCurrencyName(), "");
    }

    public ExpensesModel(String code, Timestamp timestamp, Double amountInCur, String currencyName, String typeOfCode) {
        this.description = code;
        Timestamp = timestamp;
        this.amountInCur = amountInCur;
        this.currencyName = currencyName;
        this.typeOfCode = typeOfCode;
    }
}
