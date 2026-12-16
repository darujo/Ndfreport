package ru.daru_jo.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.daru_jo.entity.OrderAccount;
import ru.daru_jo.helper.ExcelHelper;
import ru.daru_jo.service.db.FinanceResultService;
import ru.daru_jo.service.export.*;

import java.io.OutputStream;
import java.util.*;

@Slf4j
@Service
public class IncomeService {

    private DumpPercent dumpPercent;

    private DumpDeal dumpDeal;
    private DumpCoupon dumpCoupon;
    private DumpDividend dumpDividend;
    private DumpExpenses dumpExpenses;
    private DumpFinance dumpFinance;
    private DumpTax dumpTax;

    public Workbook dump( List<OrderAccount> orderAccountList, String year) {
        Workbook wb = ExcelHelper.createWorkbook();

        //readWorkbookResource("otchet.xlsx");
        Sheet sheetTax = ExcelHelper.createNewList(wb, "Налоговый лист");

        sheetTax.getPrintSetup().setLandscape(true);
        Sheet sheetFinance = ExcelHelper.createNewList(wb, "Финансовый результат");
        Sheet sheetDeal = ExcelHelper.createNewList(wb, "Сделки");
// Установка альбомной ориентации
        sheetDeal.getPrintSetup().setLandscape(true);

        // При необходимости — размер бумаги (по умолчанию A4, вертикальный)
//        sheet.getPrintSetup().setPaperSize(XSSFPrintSetup.A4_PAPERSIZE);
        Sheet sheet = ExcelHelper.createNewList(wb, "Купоны");
        sheetDeal.getPrintSetup().setLandscape(true);
        dumpCoupon.dump(wb, sheet, orderAccountList, year);
        sheet = ExcelHelper.createNewList(wb, "Дивиденды");
        sheetDeal.getPrintSetup().setLandscape(true);
        dumpDividend.dump(wb, sheet, orderAccountList, year);
        sheet = ExcelHelper.createNewList(wb, "Проценты");
        sheetDeal.getPrintSetup().setLandscape(true);
        dumpPercent.dump(wb, sheet, orderAccountList, year);
        sheet = ExcelHelper.createNewList(wb, "Общие расходы");
        sheetDeal.getPrintSetup().setLandscape(true);

        double amount = dumpExpenses.dump(wb, sheet, orderAccountList, year);
        dumpDeal.dump(wb, sheetDeal, orderAccountList, year, amount);
        dumpFinance.dump(wb, sheetFinance, year);
        dumpTax.dump(wb, sheetTax, year);
        FinanceResultService.delCode();
        return wb;
    }

    public void dump(OutputStream outputStream, List<OrderAccount> orderAccountList, String year) {
        ExcelHelper.writeWorkbook(dump(orderAccountList, year), outputStream);
    }


    public static void createHead(Sheet sheet, Integer rowNum, Integer cellStart, String[] textList, CellStyle cellStyle) {
        Row row = sheet.getRow(rowNum);
        if (row == null)
            row = sheet.createRow(rowNum);
        for (String text : textList) {
            Cell cell = row.createCell(cellStart);
            cell.setCellValue(text);
            cell.setCellStyle(cellStyle);
            cellStart++;
        }

    }

    public static void addCell(Workbook wb, Row row, Integer cellStart, Date timestamp) {
        Cell cell = row.createCell(cellStart);
        cell.setCellValue(timestamp);
        CellStyle cellStyle = wb.createCellStyle();
        cellStyle.setFont(getFont(wb, (short) 9));
        cellStyle.setDataFormat(wb.getCreationHelper().createDataFormat().getFormat("dd.mm.yyyy"));
        cell.setCellStyle(cellStyle);
    }


    public static void addCell(Workbook wb, Row row, Integer cellStart, Double amount, CellStyle style) {
        Cell cell = row.createCell(cellStart);
        if (amount == null || amount == 0) {
            cell.setCellStyle(style);
            return;
        }


        DataFormat dataFormat = wb.createDataFormat();
        if (amount % 1 == 0) {
            style.setDataFormat(dataFormat.getFormat("0"));
        } else {
            style.setDataFormat(dataFormat.getFormat("0.##"));
        }
        cell.setCellStyle(style);
        cell.setCellValue(amount);

    }

    public static void addCellPercent(Workbook wb, Row row, Integer cellStart, Double amount, CellStyle style) {
        if (amount == null)
            return;
        Cell cell = row.createCell(cellStart);

        DataFormat dataFormat = wb.createDataFormat();
        style.setDataFormat(dataFormat.getFormat("0%"));
        cell.setCellStyle(style);

        cell.setCellValue(amount);
    }


    public static void addCell(Row row, Integer cellStart, String text, CellStyle style) {
        Cell cell = row.createCell(cellStart);
        cell.setCellStyle(style);
        cell.setCellValue(text);
    }

    public static void addCell(Row row, Integer cellStart, Integer text, CellStyle style) {
        Cell cell = row.createCell(cellStart);
        cell.setCellStyle(style);
        cell.setCellValue(text);
    }

    public static CellStyle getFontStyle(Workbook wb, Short height) {
        return getCellStyleColor(wb, getFont(wb, null, null, height));
    }

    public static Font getFont(Workbook wb, Short height) {
        return getFont(wb, null, height);
    }

    public static Font getFont(Workbook wb, Boolean bold, Short height) {
        return getFont(wb, null, bold, height);
    }

    public static Font getFont(Workbook wb, IndexedColors colorNumText, Boolean bold, Short height) {
        Font font = wb.createFont();
        if (colorNumText != null) {
            font.setColor(colorNumText.getIndex());

        }
        if (bold != null) {
            font.setBold(bold);
        }
        if (height != null) {
            font.setFontHeightInPoints(height);
        }
        font.setFontName("Arial");
        return font;
    }

    public static CellStyle getCellStyleColor(Workbook wb, Font font) {
        return getCellStyleColor(wb, null, font, null, null, null);
    }

    public static CellStyle getCellStyleColor(Workbook wb, Font font, Boolean wrapText) {
        return getCellStyleColor(wb, null, font, null, null, wrapText);
    }

    public static CellStyle getCellStyleColor(Workbook wb, Color color, Font font) {
        return getCellStyleColor(wb, color, font, null, null, null);
    }

    public static CellStyle getCellStyleColor(Workbook wb, Color color, Font font, HorizontalAlignment horizontalAlignment, VerticalAlignment verticalAlignment, Boolean wrapText) {
        CellStyle cellStyle = wb.createCellStyle();
        if (color != null) {
            cellStyle.setFillBackgroundColor(color);
            cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            cellStyle.setFillForegroundColor(color);
        }
        if (font != null) {


            cellStyle.setFont(font);
        }
        if (horizontalAlignment != null) {
            cellStyle.setAlignment(horizontalAlignment);
        }
        if (verticalAlignment != null) {
            cellStyle.setVerticalAlignment(verticalAlignment);
        }
        if (wrapText != null) {
            cellStyle.setWrapText(wrapText);
        }

        return cellStyle;
    }

    @Autowired
    public void setDumpPercent(DumpPercent dumpPercent) {
        this.dumpPercent = dumpPercent;
    }

    @Autowired
    public void setDumpExpenses(DumpExpenses dumpExpenses) {
        this.dumpExpenses = dumpExpenses;
    }

    @Autowired
    public void setDumpCoupon(DumpCoupon dumpCoupon) {
        this.dumpCoupon = dumpCoupon;
    }

    @Autowired
    public void setDumpDeal(DumpDeal dumpDeal) {
        this.dumpDeal = dumpDeal;
    }

    @Autowired
    public void setDumpDividend(DumpDividend dumpDividend) {
        this.dumpDividend = dumpDividend;
    }

    @Autowired
    public void setDumpFinance(DumpFinance dumpFinance) {
        this.dumpFinance = dumpFinance;
    }

    @Autowired
    public void setDumpTax(DumpTax dumpTax) {
        this.dumpTax = dumpTax;
    }
}
