package ru.daru_jo.type;

import lombok.Getter;

@Getter
public enum OrderStatusType implements TypeEnum {
    NEW("Новый"),

    LOAD("Разбор загруженных файлов"),
    RE_LOAD("Разбор загруженных файлов повторно"),
    LOAD_ERROR("Ошибка разбора файла"),

    RE_CALCULATE("Пересчет"),
    RE_CALCULATE_ERROR("Ошибка пересчета"),

    CALCULATE("Расчет"),
    CALCULATE_ERROR("Ошибка расчет"),

    ACCOUNT("Выставление счета"),
    PAY("Ожидает оплату"),

    CALCULATE_YEAR("Расчет за год"),
    CALCULATE_YEAR_ERROR("Ошибка расчет за год"),

    DOCUMENT_PREPARATION("Подготовка документов"),
    READY("Готов");

    private final String name;

    OrderStatusType(String name) {
        this.name = name;
    }
}
