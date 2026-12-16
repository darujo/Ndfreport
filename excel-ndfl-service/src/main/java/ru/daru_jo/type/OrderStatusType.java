package ru.daru_jo.type;

import lombok.Getter;

@Getter
public enum OrderStatusType {
    NEW("Новый"),
    LOAD("Разбор загруженных файлов"),
    ERROR_LOAD("Ошибка разбора файла"),
    CALCULATE("Расчет"),
    CALCULATE_ERROR("Ошибка расчет"),
    ACCOUNT("Выставление счета"),
    PAY("Ожидает оплату"),
    DOCUMENT_PREPARATION("Подготовка документов"),
    READY("Готов");

    private final String name;

    OrderStatusType(String name) {
        this.name = name;
    }
}
