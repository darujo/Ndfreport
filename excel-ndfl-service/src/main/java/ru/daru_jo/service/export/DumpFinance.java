package ru.daru_jo.service.export;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import ru.daru_jo.helper.ExcelHelper;
import ru.daru_jo.service.IncomeService;
import ru.daru_jo.service.db.FinanceResultService;
import ru.daru_jo.type.ColorImp;

import java.util.List;

@Service
public class DumpFinance {

    public void dump(Workbook wb, Sheet sheet, String year) {
        int rowNum = 0;
        Row row = sheet.createRow(rowNum);
        Cell cell = row.createCell(0);
        cell.setCellValue(String.format("Финансовый результат за период 01/01/%s - 31/12/%s ", year, year));
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.FINANCE_HEAD), IncomeService.getFont(wb, IndexedColors.WHITE, true, null), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 1));

        rowNum = addHeadTable(wb, sheet, rowNum, "Доходы по операциям с ценными бумагами и производными финансовыми инструментами (руб.)");

        List<String> listCode = List.of("1530");
        rowNum = getAllRow(rowNum, wb, sheet, "Доходы по операциям с ЦБ, обращающимися на орг. рынке ЦБ (код %s)", listCode);

        listCode = List.of("1532","1535");
        rowNum = getAllRow(rowNum, wb, sheet, "Доходы по операциям с ПФИ, обращающимися на орг. рынке ЦБ (код %s)", listCode);

        listCode = List.of("1530","1532","1535");
        rowNum = addHeadRow(wb, sheet, rowNum, String.format("Доход с учетом сальдирования кодов %s (п.15 ст.214.1 НК)", getText(listCode)));
        rowNum = addRow(wb, sheet, rowNum, "Сумма доходов", getAmount(listCode, true));


        rowNum = addHeadRow(wb, sheet, rowNum, "Убыток, который можно перенести на будущие периоды (п.16 ст.214.1 НК)");
        listCode = List.of("1530");
        rowNum = addRow(wb, sheet, rowNum, String.format("по операциям с ЦБ (код %s)",getText(listCode)), getAmount(listCode, false));
        listCode = List.of("1532","1535");
        rowNum = addRow(wb, sheet, rowNum, String.format("по операциям с ПФИ (коды %s)",getText(listCode)), getAmount(listCode, false));

        rowNum = rowNum + 1;

        listCode = List.of("1531");
        rowNum =  getAllRow(rowNum, wb, sheet, "Доходы по операциям с ЦБ, не обращающимися на орг. рынке ЦБ (код %s)", listCode);

        listCode = List.of("1533");
        rowNum =  getAllRow(rowNum, wb, sheet, "Доходы по операциям с ПФИ, не обращающимися на орг. рынке ЦБ (код %s)", listCode);

        listCode = List.of("1536");
        rowNum =  getAllRow(rowNum, wb, sheet, "Доходы по операциям с ЦБ, не обращающимися на орг. рынке ЦБ, которые на момент приобретения были обращающимися (код %s)", listCode);

        listCode = List.of("1520");
        rowNum = addHeadTable(wb, sheet, rowNum, String.format("Доходы по операциям с валютой, металлами, товарами (код %s) (руб.)",getText(listCode)));
        rowNum = getRowAndResult(wb,sheet, rowNum, listCode);

        listCode = List.of("6013");
        rowNum = addHeadTable(wb, sheet, rowNum, String.format("Доходы по операциям с валютой, металлами, товарами (код %s) (руб.)",getText(listCode)));
        rowNum = addRowResult(wb, sheet, rowNum, "Итого:", getAmount(listCode, true) );

        listCode = List.of("1010");
        rowNum = addHeadTable(wb, sheet, rowNum, String.format("Доходы по операциям с валютой, металлами, товарами (код %s) (руб.)",getText(listCode)));
        rowNum = addRow(wb, sheet, rowNum, "Сумма доходов", getAmount(listCode, true));
        rowNum = addRow(wb, sheet, rowNum, "Сумма налога, уплаченная в ин. государствах", getAmount(listCode, false));
        rowNum = addRow(wb, sheet, rowNum, "Сумма налога, уплаченная в ин. государствах, к зачету", getAmount(List.of("credit in"), true));
        addRowResult(wb, sheet, rowNum, "Сумма налога к уплате в РФ:", getAmount(List.of("payment"), true) );
        sheet.setColumnWidth(0, 80 * 256);
        sheet.autoSizeColumn(1,true);

    }

    private Integer getAllRow(Integer rowNum, Workbook wb, Sheet sheet, String format, List<String> listCode) {
        rowNum = addHeadRow(wb, sheet, rowNum, String.format(format, getText(listCode)));
        return getRowAndResult(wb, sheet, rowNum, listCode);
    }

    private @NonNull Integer getRowAndResult(Workbook wb, Sheet sheet, Integer rowNum, List<String> listCode) {
        rowNum = addRow(wb, sheet, rowNum, "Сумма доходов", getAmount(listCode, true));
        rowNum = addRow(wb, sheet, rowNum, "Сумма расходов", getAmount(listCode, false));
        rowNum = addRowResult(wb, sheet, rowNum, "Итого:", getAmount(listCode, true) + getAmount(listCode, false));
        return rowNum;
    }

    private static Integer addHeadTable(Workbook wb, Sheet sheet, Integer rowNum, String text) {
        rowNum = rowNum + 1;
        Cell cell;
        Row row;
        row = sheet.createRow(rowNum);
        cell = row.createCell(0);
        cell.setCellValue(text);
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.FINANCE_TABLE_HEAD), IncomeService.getFont(wb, (short) 9), HorizontalAlignment.LEFT, VerticalAlignment.CENTER, false));
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 1));
        return rowNum;
    }

    private static Integer addHeadRow(Workbook wb, Sheet sheet, Integer rowNum, String text) {
        rowNum = rowNum + 1;
        Cell cell;
        Row row;
        row = sheet.createRow(rowNum);
        cell = row.createCell(0);
        cell.setCellValue(text);
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.FINANCE_TABLE_HEAD_ROW), IncomeService.getFont(wb, (short) 9), HorizontalAlignment.LEFT, VerticalAlignment.CENTER, false));
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 1));
        return rowNum;
    }

    private static Integer addRow(Workbook wb, Sheet sheet, Integer rowNum, String text, Double amount) {
        rowNum = rowNum + 1;
        Cell cell;
        Row row;
        row = sheet.createRow(rowNum);
        cell = row.createCell(0);
        cell.setCellValue(text);
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, IncomeService.getFont(wb, (short) 9), HorizontalAlignment.LEFT, VerticalAlignment.CENTER, false));

        cell = row.createCell(1);
        cell.setCellValue(amount);
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, IncomeService.getFont(wb, (short) 9), HorizontalAlignment.LEFT, VerticalAlignment.CENTER, false));
//        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 1));
        return rowNum;
    }

    private static Integer addRowResult(Workbook wb, Sheet sheet, Integer rowNum, String text, Double amount) {
        rowNum = rowNum + 1;
        Cell cell;
        Row row;
        row = sheet.createRow(rowNum);
        cell = row.createCell(0);
        cell.setCellValue(text);
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.FINANCE_TABLE_HEAD_RESULT), IncomeService.getFont(wb, (short) 9), HorizontalAlignment.LEFT, VerticalAlignment.CENTER, false));

        cell = row.createCell(1);
        cell.setCellValue(amount);
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.FINANCE_TABLE_HEAD_RESULT), IncomeService.getFont(wb, (short) 9), HorizontalAlignment.LEFT, VerticalAlignment.CENTER, false));
//        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 1));
        return rowNum;
    }


    public double getAmount(List<String> codeList, boolean plus) {
        return FinanceResultService.getAmount(codeList,plus);
    }

    private String getText(List<?> list) {
        return list.toString();
    }
}
