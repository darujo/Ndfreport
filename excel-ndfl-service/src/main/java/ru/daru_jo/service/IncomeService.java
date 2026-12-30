package ru.daru_jo.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.daru_jo.entity.OrderAccount;
import ru.daru_jo.helper.*;
import ru.daru_jo.model.ExpensesModel;
import ru.daru_jo.model.Move;
import ru.daru_jo.service.db.FinanceResultService;
import ru.daru_jo.service.export.*;

import java.time.LocalDate;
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

    public void dump(String fileName, List<OrderAccount> orderAccountList, String year) {
        Workbook wb = ExcelHelper.createWorkbook();
        try {


            StyleSaver.newWb(wb);
            //readWorkbookResource("otchet.xlsx");
            Sheet sheetTax = ExcelHelper.createNewList(wb, "Налоговый лист", true);

            Sheet sheetFinance = ExcelHelper.createNewList(wb, "Финансовый результат");
            Sheet sheetDeal = ExcelHelper.createNewList(wb, "Сделки", true);
            Sheet sheet = ExcelHelper.createNewList(wb, "Купоны", true);
            dumpCoupon.dump(wb, sheet, orderAccountList, year);
            Map<String, List<ExpensesModel>> mapExpenses = new HashMap<>();
            sheet = ExcelHelper.createNewList(wb, "Дивиденды", true);
            dumpDividend.dump(wb, sheet, orderAccountList, year, mapExpenses);
            sheet = ExcelHelper.createNewList(wb, "Проценты", true);
            dumpPercent.dump(wb, sheet, orderAccountList, year
//                , mapExpenses
            );
            sheet = ExcelHelper.createNewList(wb, "Общие расходы", true);
            Move move = dumpDeal.addMove(orderAccountList);

            move.workExpenses(mapExpenses);
            double amount = dumpExpenses.dump(wb, sheet, orderAccountList, year, mapExpenses);
            dumpDeal.dump(wb, sheetDeal, move, year, amount);
            dumpFinance.dump(wb, sheetFinance, year);
            dumpTax.dump(wb, sheetTax, year);
            FinanceResultService.delCode();
            ExcelHelper.writeWorkbook(wb, fileName);
        } finally {
            StyleSaver.delWb(wb);
        }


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

    public static void addCell(Workbook wb, Row row, Integer cellStart, LocalDate timestamp) {
        Cell cell = row.createCell(cellStart);
        cell.setCellValue(timestamp);
        CellStyle cellStyle = wb.createCellStyle();
        cellStyle.setFont(getFont(wb, (short) 9));
        cellStyle.setDataFormat(wb.getCreationHelper().createDataFormat().getFormat("dd.mm.yyyy"));
        cell.setCellStyle(cellStyle);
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
//        if (amount % 1 == 0) {
//            style.setDataFormat(dataFormat.getFormat("0"));
//        } else {
//            style.setDataFormat(dataFormat.getFormat(
//                    "0,##;-0,##"));
        style.setDataFormat(dataFormat.getFormat("General"));
//        }

        cell.setCellStyle(style);
//        cell.setCellValue((double) Math.round(amount * 100) / 100);
        cell.setCellValue(amount);
    }

    public static void addCellFinance(Workbook wb, Row row, Integer cellStart, Double amount, CellStyle style) {
        Cell cell = row.createCell(cellStart);
        if (amount == null || amount == 0) {
            cell.setCellStyle(style);
            return;
        }


        DataFormat dataFormat = wb.createDataFormat();
        style.setDataFormat(dataFormat.getFormat("### ### ##0.00"));
        cell.setCellStyle(style);
//        cell.setCellValue((double) Math.round(amount * 100) / 100);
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

    public static Font getFont(Workbook wb) {
        return getFont(wb, null);
    }

    public static Font getFont(Workbook wb, Short height) {
        return getFont(wb, null, height);
    }

    public static Font getFont(Workbook wb, Boolean bold, Short height) {
        return getFont(wb, null, bold, height);
    }


    public static Font getFont(Workbook wb, IndexedColors colorNumText, Boolean bold, Short height) {
        return ExcelHelper.getFont(wb, colorNumText, "Arial", bold, height);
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
        return ExcelHelper.getCellStyleColor(wb, color, font, horizontalAlignment, verticalAlignment, wrapText);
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
