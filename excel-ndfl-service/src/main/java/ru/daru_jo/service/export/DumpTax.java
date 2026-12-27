package ru.daru_jo.service.export;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.stereotype.Service;
import ru.daru_jo.helper.ExcelHelper;
import ru.daru_jo.service.IncomeService;
import ru.daru_jo.service.db.FinanceResultService;
import ru.daru_jo.type.ColorImp;

import java.util.ArrayList;
import java.util.List;

@Service
public class DumpTax {
    private Double round0 (Double amount){
        if (amount== null){
            return null;
        }
        return (double) Math.round(amount);
    }

    public void dump(Workbook wb, Sheet sheet, String year) {
        List<List<String>> listCode = new ArrayList<>();
        int rowNum = 0;
        Row row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                String.format("Налоговый лист за период 01.01.%s - 31.12.%s ", year, year),
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.TAX_HEAD_ONE), IncomeService.getFont(wb, IndexedColors.WHITE, true, (short) 14), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null)
        );

//        rowNum = rowNum + 1;
//        row = sheet.createRow(rowNum);
//        IncomeService.addCell(
//                row,
//                1,
//                "Основная налоговая база",
//                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.TAX_HEAD_TWO), IncomeService.getFont(wb, IndexedColors.WHITE, true, null), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null)
//        );
//        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 1, 4));
        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        CellStyle cellStyle = IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.TAX_HEAD_THREE), IncomeService.getFont(wb, IndexedColors.WHITE, true, null), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, true);
        List<String> list = List.of("1010");
        int cellNum = 0;
        if (FinanceResultService.getAvailCode(list)) {
            listCode.add(list);
            IncomeService.addCell(
                    row,
                    ++cellNum,
                    "Дивиденды (1010)",
                    cellStyle
            );
        }

        list = List.of("1530", "1532", "1535");
        if (FinanceResultService.getAvailCode(list)) {
            listCode.add(list);
            IncomeService.addCell(
                    row,
                    ++cellNum,
                    "ЦБ и ПФИ (1530, 1532, 1535)",
                    cellStyle
            );
        }

        list = List.of("1520");
        if (FinanceResultService.getAvailCode(list)) {
            listCode.add(list);
            IncomeService.addCell(
                    row,
                    ++cellNum,
                    "Валюта, металлы, товары (1520)",
                    cellStyle
            );
        }

        list = List.of("6013");
        if (FinanceResultService.getAvailCode(list)) {
            listCode.add(list);
            IncomeService.addCell(
                    row,
                    ++cellNum,
                    "Проценты (6013)",
                    cellStyle
            );
        }
        if (!listCode.isEmpty()) {
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, listCode.size()));
        }
        CellStyle StyleFirstColum = IncomeService.getCellStyleColor(wb, null, IncomeService.getFont(wb), HorizontalAlignment.LEFT, VerticalAlignment.CENTER, true);
        CellStyle StyleSecondColum = IncomeService.getCellStyleColor(wb, null, IncomeService.getFont(wb), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null);
        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                "Сумма доходов",
                StyleFirstColum
        );

        for (int i = 1; i <= listCode.size(); i++) {
            IncomeService.addCellFinance(
                    wb,
                    row,
                    i,
                    getAmount(listCode.get(i - 1), true),
                    StyleSecondColum
            );
        }
        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                "Сумма доходов, не подлежащих налогообложению",
                StyleFirstColum
        );

        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                "Сумма доходов, подлежащих налогообложению",
                StyleFirstColum
        );
        for (int i = 1; i <= listCode.size(); i++) {
            IncomeService.addCellFinance(
                    wb,
                    row,
                    i,
                    getAmount(listCode.get(i - 1), true),
                    StyleSecondColum
            );

        }
        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                "Сумма налоговых вычетов",
                StyleFirstColum
        );

        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                "Сумма расходов",
                StyleFirstColum
        );

        for (int i = 1; i <= listCode.size(); i++) {
            IncomeService.addCellFinance(
                    wb,
                    row,
                    i,
                    -1* getAmount(listCode.get(i - 1), false),
                    StyleSecondColum
            );
        }

        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                "Налоговая база",
                StyleFirstColum
        );

        double amountAll = 0;
        for (int i = 1; i <= listCode.size(); i++) {
            double amount = getAmount(listCode.get(i - 1), true) + getAmount(listCode.get(i - 1), false);
            amountAll = amountAll + amount;
            IncomeService.addCellFinance(
                    wb,
                    row,
                    i,
                    amount,
                    StyleSecondColum
            );
        }
        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                "Налоговая база итого",
                IncomeService.getCellStyleColor(wb, null, IncomeService.getFont(wb, true, (short) 12), HorizontalAlignment.LEFT, VerticalAlignment.CENTER, null)
        );
        IncomeService.addCellFinance(
                wb,
                row,
                1,
                amountAll,
                IncomeService.getCellStyleColor(wb, null, IncomeService.getFont(wb, true, (short) 12), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null)
        );

        rowNum = rowNum + 2;
        row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                "Сумма налога исчисленная:",
                StyleFirstColum
        );

        double percent = (amountAll > 2400000 ? 2400000 : amountAll) / 100 * 13;
        percent = round0(percent);
        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                "по ставке 13%",
                StyleFirstColum
        );

        IncomeService.addCellFinance(
                wb,
                row,
                1,
                percent,
                StyleSecondColum
        );

        double percentAll = percent;

        percent = (amountAll < 2400000 ? 0 : amountAll - 2400000) / 100 * 15;
        percent = round0(percent);
        percentAll = percentAll + percent;

        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                "по ставке 15%",
                StyleFirstColum
        );

        IncomeService.addCellFinance(
                wb,
                row,
                1,
                percent,
                StyleSecondColum
        );

        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                "Сумма налога, уплаченная в ин. государствах, к зачету",
                StyleFirstColum
        );

        percent = getAmount(List.of("credit in"), true);
        IncomeService.addCellFinance(
                wb,
                row,
                1,
                percent,
                StyleSecondColum
        );
        percentAll = percentAll - percent;

        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                "Сумма налога к уплате",
                StyleFirstColum
        );

        IncomeService.addCellFinance(
                wb,
                row,
                1,
                percentAll,
                StyleSecondColum
        );

        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                "Сумма налога к возврату",
                StyleFirstColum
        );

        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                "Итого к уплате",
                IncomeService.getCellStyleColor(wb, null, IncomeService.getFont(wb, true, (short) 12), HorizontalAlignment.LEFT, VerticalAlignment.CENTER, null)
        );
        IncomeService.addCellFinance(
                wb,
                row,
                1,
                percentAll,
                IncomeService.getCellStyleColor(wb, null, IncomeService.getFont(wb, true, (short) 12), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null)
        );
        sheet.autoSizeColumn(0, true);

        for (int i = 1; i <= listCode.size(); i++) {
            //sheet.setColumnWidth(i, 180 * 256 / listCode.size());
            sheet.setColumnWidth(i, 20 * 256);

        }
//        sheet.setColumnWidth(0, (180 - 30 * listCode.size()) * 256);
//        sheet.autoSizeColumn(2, true);
//        sheet.autoSizeColumn(3, true);
//        sheet.autoSizeColumn(4, true);
//        sheet.autoSizeColumn(5, true);


    }

    public double getAmount(List<String> codeList, boolean plus) {
        return FinanceResultService.getAmount(codeList, plus);
    }
}
