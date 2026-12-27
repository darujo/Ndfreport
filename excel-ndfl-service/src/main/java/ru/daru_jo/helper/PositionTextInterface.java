package ru.daru_jo.helper;

import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;

public interface PositionTextInterface {
    HorizontalAlignment getHorizontal();

    VerticalAlignment getVertical();

    Boolean getWrapText();
}
