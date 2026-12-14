package ru.daru_jo.type;

import lombok.Getter;

@Getter
public enum OrderStatusType {
    NEW("Новый"),
    ERROR_LOAD("Ошибка разбора файла"),
    CALCULATE("Расчет"),
    PAY("ОЖидает оплату"),
    DOCUMENT_PREPARATION("Подготовка документов"),
    READY("Готов");

    private final String name;

    OrderStatusType(String name) {
        this.name = name;
    }
}
