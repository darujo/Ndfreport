package ru.daru_jo.type;

import lombok.Getter;

@Getter
public enum OrderStatusType implements TypeEnum {
    NEW("Новый",true,false,false),

    LOAD("Разбор загруженных файлов",true,false,false),
    RE_LOAD("Разбор загруженных файлов повторно",true,false,false),
    LOAD_ERROR("Ошибка разбора файла",false,false,false),

    RE_CALCULATE("Пересчет",true,false,false),
    RE_CALCULATE_ERROR("Ошибка пересчета",false,false,false),

    CALCULATE("Расчет",true,false,false),
    CALCULATE_ERROR("Ошибка расчет",false,false,false),

    ACCOUNT("Выставление счета",true,false,false),
    PAY("Ожидает оплату",true,true,false),

    CALCULATE_YEAR("Расчет за год",false,false,false),
    CALCULATE_YEAR_ERROR("Ошибка расчет за год",false,false,false),

    DOCUMENT_PREPARATION("Подготовка документов",true,false,false),
    READY("Готов",true,false,true);

    private final String name;
    private final boolean view;
    private final boolean pay;
    private final boolean documentGet;

    OrderStatusType(String name, boolean view, boolean pay, boolean documentGet) {
        this.name = name;
        this.view = view;
        this.pay = pay;
        this.documentGet = documentGet;
    }
}
