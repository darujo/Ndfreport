package ru.daru_jo.type;

import lombok.Getter;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import ru.daru_jo.helper.PositionTextInterface;

@Getter
public enum PositionImp implements PositionTextInterface {
    CENTER_CENTER(
            HorizontalAlignment.CENTER,
            VerticalAlignment.CENTER,
            null),
    CENTER_CENTER_WRAP(
            HorizontalAlignment.CENTER,
            VerticalAlignment.CENTER,
            true),
    LEFT_CENTER(
            null,
            VerticalAlignment.CENTER,
            null),
    RIGHT_CENTER(
            HorizontalAlignment.RIGHT,
            VerticalAlignment.CENTER,
            null),
    WRAP(null,
            null,
            true)
    ;
    private final HorizontalAlignment horizontal;
    private final VerticalAlignment vertical;
    private final Boolean wrapText;


    PositionImp(HorizontalAlignment horizontal, VerticalAlignment vertical, Boolean wrapText) {
        this.horizontal = horizontal;
        this.vertical = vertical;
        this.wrapText = wrapText;
    }
}
