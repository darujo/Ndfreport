package ru.daru_jo.type;

import lombok.Getter;

import java.util.List;

@Getter
public enum OperationType {
    COMMISSION_SALE("Комиссия за продажу"),
    COMMISSION_BUY("Комиссия за покупку"),
    BUY_LONG("Приобретение позиции LONG"),
    SALE_LONG("Продажа позиции LONG"),
    BUY_SHORT("Приобретение позиции SHORT"),
    SALE_SHORT("Продажа позиции SHORT"),

    COUPON_PAYMENT("Купонный платеж",
            List.of("Bond Coupon Payment ","Купонный платеж облигации ")),
    COUPON_NKD("НКД за продажу",
            List.of("Sold Accrued Interest ","Начисленные проценты за продажу ")),
    COUPON_NKD_MINUS("Отрицательный НКД",
            List.of("Purchase Accrued Interest ","Начисленные проценты за покупку ")),
    BOND_FULL_CALL ("Досрочное погашение"),
    BOND_CLOSED_LOT("Приобретение позиции"),
    INTEREST("Проценты",
            List.of("")),
    INTEREST_FEES("Проценты комиссии с +"),
    INTEREST_CYEP_FEES("Аренда ценных бумаг"),
    EXPENSES("Общие расходы"),
    EXPENSES_FEES("Общие расходы комиссия с -"),
    EXPENSES_INTEREST_PAID("Ставка брокера: уплачено"),
    EXPENSES_TRANSACTION_FEES("Комиссия за перевод")
    ;


    private final String text;
    private final List<String> parsText;

    OperationType(String text) {
        this.text = text;
        this.parsText = null;
    }
    OperationType(String text, List<String> parsText) {
        this.parsText = parsText;
        this.text = text;
    }

}
