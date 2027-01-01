package ru.daru_jo.helper;


import ru.daru_jo.dto.AttrDto;
import ru.daru_jo.type.TypeEnum;

import java.util.ArrayList;
import java.util.List;

public class EnumHelper {
    public static List<AttrDto<Enum<?>>> getList(Enum<? extends TypeEnum>  [] enumObj ){
        List<AttrDto<Enum<?>>> list = new ArrayList<>();
        for (Enum<?> enumOne : enumObj){
            if(enumOne instanceof TypeEnum){
                list.add(new AttrDto<>(enumOne,((TypeEnum) enumOne).getName()));
            }
        }
        return list;
    }
}
