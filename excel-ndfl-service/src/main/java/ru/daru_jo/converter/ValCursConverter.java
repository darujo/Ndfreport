package ru.daru_jo.converter;

import ru.daru_jo.dto.Valute;
import ru.daru_jo.entity.CursVal;

import java.time.LocalDate;

public class ValCursConverter {
    public static CursVal getCursVal(LocalDate timestamp, Valute valute) {
        return new CursVal(null, valute.getNumCode(), valute.getCharCode(), valute.getNominal(), valute.getName(), valute.getValue(), valute.getValUnitRate(), valute.getId(), timestamp);
    }
}
