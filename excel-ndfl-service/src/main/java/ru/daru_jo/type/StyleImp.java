package ru.daru_jo.type;

import lombok.Getter;
import ru.daru_jo.helper.ColorInterface;
import ru.daru_jo.helper.FontInterface;
import ru.daru_jo.helper.PositionTextInterface;
import ru.daru_jo.helper.StyleInterface;

@Getter
public enum StyleImp implements StyleInterface {
    HEAD(FontImp.BOLD_WHITE, PositionImp.CENTER_CENTER, ColorImp.HEAD),
    CATEGORY(FontImp.BOLD, PositionImp.LEFT_CENTER, ColorImp.CATEGORY),
    TABLE_HEAD(FontImp.BOLD_9, null, ColorImp.TABLE_HEAD),
    REVENUE(FontImp.BOLD_9, null, ColorImp.REVENUE),
    EXPENDITURE(FontImp.BOLD_9, null, ColorImp.EXPENDITURE),
    REVENUE_RESULT(FontImp.BOLD_9, null, ColorImp.REVENUE_RESULT),
    EXPENDITURE_RESULT(FontImp.BOLD_9, null, ColorImp.EXPENDITURE_RESULT),
    COLUMN_HEAD_REVENUE(FontImp.BOLD_9, PositionImp.WRAP, ColorImp.COLUMN_HEAD_REVENUE),
    COLUMN_HEAD_EXPENDITURE(FontImp.BOLD_9, PositionImp.WRAP, ColorImp.COLUMN_HEAD_EXPENDITURE),
    TABLE_RESULT(FontImp.BOLD_9, null, ColorImp.TABLE_RESULT),
    RESULT(FontImp.BOLD_9, PositionImp.LEFT_CENTER, ColorImp.RESULT),
    RESULT_CENTER(FontImp.BOLD_9, PositionImp.CENTER_CENTER, ColorImp.RESULT),
    RESULT_RIGHT(FontImp.BOLD_9, PositionImp.RIGHT_CENTER, ColorImp.RESULT),

    DIVIDEND_RF(FontImp.BOLD_9, null, ColorImp.DIVIDEND_RF),
    //    DIVIDEND_COLUMN_HEAD_REVENUE(230,239,221),
//    DIVIDEND_COLUMN_HEAD_EXPENDITURE(248,229,216),
    DIVIDEND_COLUMN_HEAD_RF(FontImp.BOLD_9, PositionImp.WRAP, ColorImp.DIVIDEND_COLUMN_HEAD_RF),
//
    FINANCE_HEAD(FontImp.BOLD_WHITE,PositionImp.CENTER_CENTER,ColorImp.FINANCE_HEAD),
    FINANCE_TABLE_HEAD(FontImp.BOLD_9,PositionImp.LEFT_CENTER,ColorImp.FINANCE_TABLE_HEAD),
    FINANCE_TABLE_HEAD_ROW(FontImp.BOLD_9,PositionImp.LEFT_CENTER,ColorImp.FINANCE_TABLE_HEAD_ROW),
    FINANCE_TABLE_HEAD_RESULT_LEFT(FontImp.BOLD_9,PositionImp.LEFT_CENTER,ColorImp.FINANCE_TABLE_HEAD_RESULT),
    FINANCE_TABLE_HEAD_RESULT_RIGHT(FontImp.BOLD_9,PositionImp.RIGHT_CENTER,ColorImp.FINANCE_TABLE_HEAD_RESULT),

    TAX_HEAD_ONE(FontImp.BOLD_WHITE_14, PositionImp.CENTER_CENTER, ColorImp.TAX_HEAD_ONE),

    //,
//    TAX_HEAD_TWO (168,50,92),
    TAX_HEAD_THREE(FontImp.BOLD_WHITE, PositionImp.CENTER_CENTER_WRAP, ColorImp.TAX_HEAD_THREE);
    private final FontInterface font;
    private final PositionTextInterface positionText;
    private final ColorInterface color;

    StyleImp(FontInterface font, PositionTextInterface positionText, ColorInterface color) {
        this.font = font;
        this.positionText = positionText;
        this.color = color;
    }
}
