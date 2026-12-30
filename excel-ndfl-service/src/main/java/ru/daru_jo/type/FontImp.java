package ru.daru_jo.type;

import lombok.Getter;
import org.apache.poi.ss.usermodel.IndexedColors;
import ru.daru_jo.helper.FontInterface;

@Getter
public enum FontImp implements FontInterface {
    BOLD(true, null, null),
    BOLD_9(true, null, 9),
    BOLD_WHITE(true, IndexedColors.WHITE, null),
    BOLD_WHITE_14(true, IndexedColors.WHITE, 14)
    ;
    private final boolean bold;
    private final IndexedColors ColorNumText;
    private final Short Height;

    FontImp(boolean bold, IndexedColors colorNumText, Integer height) {

        this.bold = bold;
        ColorNumText = colorNumText;
        Height = height == null ? null : height.shortValue();
    }
}
