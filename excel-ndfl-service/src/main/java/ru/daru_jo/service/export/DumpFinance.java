package ru.daru_jo.service.export;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import ru.daru_jo.helper.StyleSaver;
import ru.daru_jo.service.IncomeService;
import ru.daru_jo.service.db.FinanceResultService;
import ru.daru_jo.type.StyleImp;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class DumpFinance {
    private Double round0(Double amount) {
        if (amount == null) {
            return null;
        }
        return (double) Math.round(amount);
    }

    public void dump(Workbook wb, Sheet sheet, String year) {
        AtomicInteger rowNum = new AtomicInteger(0);
        Row row = sheet.createRow(rowNum.get());
        Cell cell = row.createCell(0);
        cell.setCellValue(String.format("Финансовый результат за период 01.01.%s - 31.12.%s ", year, year));
        cell.setCellStyle(StyleSaver.getStyle(wb, StyleImp.FINANCE_HEAD));
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 1));

        addHeadTable(wb, sheet, rowNum, "Доходы по операциям с ценными бумагами и производными финансовыми инструментами (руб.)");

        List<String> listCode = List.of("1530");
        double amount1530 = getAllRow(rowNum, wb, sheet, "Доходы по операциям с ЦБ, обращающимися на орг. рынке ЦБ (код %s)", listCode);

        listCode = List.of("1532", "1535");
        double amount1532 = getAllRow(rowNum, wb, sheet, "Доходы по операциям с ПФИ, обращающимися на орг. рынке ЦБ (код %s)", listCode);

        listCode = List.of("1530", "1532", "1535");
        addHeadRow(wb, sheet, rowNum, String.format("Доход с учетом сальдирования кодов %s (п.15 ст.214.1 НК)", getText(listCode)));
        double amountAll = getResult(listCode);
        addRow(wb, sheet, rowNum, "Сумма доходов", amountAll > 0 ? amountAll : 0);
        if (amountAll >= 0) {
            amount1532 = 0.0;
            amount1530 = 0.0;
        } else {
            if (amount1532 > 0) {
                amount1530 = amountAll;
            } else if (amount1530 > 0) {
                amount1532 = amountAll;
            }
        }

        addHeadRow(wb, sheet, rowNum, "Убыток, который можно перенести на будущие периоды (п.16 ст.214.1 НК)");
        listCode = List.of("1530");
        addRow(wb, sheet, rowNum, String.format("по операциям с ЦБ (код %s)", getText(listCode)), amount1530);
        listCode = List.of("1532", "1535");
        addRow(wb, sheet, rowNum, String.format("по операциям с ПФИ (коды %s)", getText(listCode)), amount1532);

        rowNum.incrementAndGet();

        listCode = List.of("1531");
        getAllRow(rowNum, wb, sheet, "Доходы по операциям с ЦБ, не обращающимися на орг. рынке ЦБ (код %s)", listCode);

        listCode = List.of("1533");
        getAllRow(rowNum, wb, sheet, "Доходы по операциям с ПФИ, не обращающимися на орг. рынке ЦБ (код %s)", listCode);

        listCode = List.of("1536");
        getAllRow(rowNum, wb, sheet, "Доходы по операциям с ЦБ, не обращающимися на орг. рынке ЦБ, которые на момент приобретения были обращающимися (код %s)", listCode);

        listCode = List.of("1520");
        addHeadTable(wb, sheet, rowNum, String.format("Доходы по операциям с валютой, металлами, товарами (код %s) (руб.)", getText(listCode)));
        getRowAndResult(wb, sheet, rowNum, listCode);

        listCode = List.of("6013");
        addHeadTable(wb, sheet, rowNum, String.format("Доходы в виде процентов (код %s) (руб.)", getText(listCode)));
        addRowResult(wb, sheet, rowNum, "Итого:", getAmount(listCode, true));

        listCode = List.of("1010");
        addHeadTable(wb, sheet, rowNum, String.format("Доходы в виде дивидендов (код %s) (руб.)", getText(listCode)));
        addRow(wb, sheet, rowNum, "Сумма доходов", getAmount(listCode, true));
        addRow(wb, sheet, rowNum, "Сумма налога, уплаченная в ин. государствах", round0(getAmount(List.of("DivTax"), true)));
        addRow(wb, sheet, rowNum, "Сумма налога, уплаченная в ин. государствах, к зачету", round0(getAmount(List.of("credit in"), true)));
        addRowResult(wb, sheet, rowNum, "Сумма налога к уплате в РФ:", round0(getAmount(List.of("payment"), true)));
        sheet.setColumnWidth(0, 90 * 256);
        sheet.setColumnWidth(1, 20 * 256);
//        sheet.autoSizeColumn(1, true);

    }

    private Double getAllRow(AtomicInteger rowNum, Workbook wb, Sheet sheet, String format, List<String> listCode) {
        addHeadRow(wb, sheet, rowNum, String.format(format, getText(listCode)));
        return getRowAndResult(wb, sheet, rowNum, listCode);
    }

    private @NonNull Double getRowAndResult(Workbook wb, Sheet sheet, AtomicInteger rowNum, List<String> listCode) {
        addRow(wb, sheet, rowNum, "Сумма доходов", getAmount(listCode, true));
        addRow(wb, sheet, rowNum, "Сумма расходов", getAmount(listCode, false));
        Double amount = getResult(listCode);
        addRowResult(wb, sheet, rowNum, "Итого:", amount);
        return amount;
    }

    private static void addHeadTable(Workbook wb, Sheet sheet, AtomicInteger rowNum, String text) {

        Row row = sheet.createRow(rowNum.incrementAndGet());
        IncomeService.addCell(row, 0, text, StyleSaver.getStyle(wb, StyleImp.FINANCE_TABLE_HEAD));
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 1));

    }

    private static void addHeadRow(Workbook wb, Sheet sheet, AtomicInteger rowNum, String text) {
        Row row = sheet.createRow(rowNum.incrementAndGet());
        IncomeService.addCell(row, 0, text, StyleSaver.getStyle(wb, StyleImp.FINANCE_TABLE_HEAD_ROW));
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 1));

    }

    private static void addRow(Workbook wb, Sheet sheet, AtomicInteger rowNum, String text, Double amount) {
        Row row = sheet.createRow(rowNum.incrementAndGet());
        CellStyle cellStyle = IncomeService.getCellStyleColor(wb, null, IncomeService.getFont(wb, (short) 9), HorizontalAlignment.LEFT, VerticalAlignment.CENTER, false);
        IncomeService.addCell(row, 0, text, cellStyle);
        cellStyle = IncomeService.getCellStyleColor(wb, null, IncomeService.getFont(wb, (short) 9), HorizontalAlignment.RIGHT, VerticalAlignment.CENTER, false);
        IncomeService.addCellFinance(wb, row, 1, amount, cellStyle);

    }

    private static void addRowResult(Workbook wb, Sheet sheet, AtomicInteger rowNum, String text, Double amount) {
        Row row = sheet.createRow(rowNum.incrementAndGet());
        CellStyle cellStyle = StyleSaver.getStyle(wb,StyleImp.FINANCE_TABLE_HEAD_RESULT_LEFT);
        IncomeService.addCell(row, 0, text, cellStyle);
        cellStyle = StyleSaver.getStyle(wb,StyleImp.FINANCE_TABLE_HEAD_RESULT_RIGHT);
        IncomeService.addCellFinance(wb, row, 1, amount, cellStyle);
    }

    private Double getResult(List<String> codeList) {

        return getAmount(codeList, true) + getAmount(codeList, false);
    }

    public double getAmount(List<String> codeList, boolean plus) {
        return FinanceResultService.getAmount(codeList, plus);
    }

    private String getText(List<?> list) {
        String text = list.toString();
        return text.substring(1, text.length() - 1);
    }
}
