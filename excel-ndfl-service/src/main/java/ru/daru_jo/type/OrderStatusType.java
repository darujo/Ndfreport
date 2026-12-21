package ru.daru_jo.type;

import lombok.Getter;
import ru.darujo.type.TypeEnum;

@Getter
public enum OrderStatusType implements TypeEnum {
    NEW("Новый"),
    LOAD("Разбор загруженных файлов"),
    ERROR_LOAD("Ошибка разбора файла"),

    RE_CALCULATE("Пересчет"),
    RE_CALCULATE_ERROR("Ошибка пересчета"),

    CALCULATE("Расчет"),
    CALCULATE_ERROR("Ошибка расчет"),

    ACCOUNT("Выставление счета"),
    PAY("Ожидает оплату"),
    DOCUMENT_PREPARATION("Подготовка документов"),
    READY("Готов"),
    CALCULATE_YEAR("Расчет за год"),
    CALCULATE_YEAR_ERROR("Ошибка расчет за год");

    private final String name;

    OrderStatusType(String name) {
        this.name = name;
    }
}
