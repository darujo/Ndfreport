package ru.daru_jo.helper;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Workbook;

import java.util.HashMap;
import java.util.Map;

public class StyleSaver {

    private static final Map<Workbook,Map<StyleInterface, CellStyle>> map = new HashMap<>();

    public static void newWb(Workbook wb) {
        map.computeIfAbsent(wb,workbook -> new HashMap<>());
    }

    public static CellStyle getStyle(Workbook wb,StyleInterface style){
        return map.get(wb).computeIfAbsent(style,styleInterface -> ExcelHelper.getCellStyle(wb,styleInterface));
    }

    public static void delWb(Workbook wb) {
        map.remove(wb);
    }

}
