package ru.daru_jo.service.export;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.stereotype.Service;
import ru.daru_jo.helper.ExcelHelper;
import ru.daru_jo.service.IncomeService;
import ru.daru_jo.service.db.FinanceResultService;
import ru.daru_jo.type.ColorImp;

import java.util.List;

@Service
public class DumpTax {
    private final List<List<String>> listCode = List.of(List.of("1530", "1532", "1535"),List.of("1520"),List.of("6013"),List.of("1010"));

    public void dump(Workbook wb, Sheet sheet, String year) {

        int rowNum = 0;
        Row row = sheet.createRow(rowNum);
        Cell cell = row.createCell(1);
        cell.setCellValue(String.format("Налоговый лист за период 01/01/%s - 31/12/%s ", year, year));
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.TAX_HEAD_ONE), IncomeService.getFont(wb, IndexedColors.WHITE, true, (short) 14), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 1, 4));
        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        cell = row.createCell(1);
        cell.setCellValue("Основная налоговая база");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.TAX_HEAD_TWO), IncomeService.getFont(wb, IndexedColors.WHITE, true, null), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 1, 3));
        cell = row.createCell(4);
        cell.setCellValue("Дивиденды (1010)");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.TAX_HEAD_TWO), IncomeService.getFont(wb, IndexedColors.WHITE, true, null), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum + 1, 4, 4));
        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        cell = row.createCell(1);
        cell.setCellValue("ЦБ и ПФИ (1530, 1532, 1535)");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.TAX_HEAD_THREE), IncomeService.getFont(wb, IndexedColors.WHITE, true, null), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
//        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 1, 1));

        cell = row.createCell(2);
        cell.setCellValue("Валюта, металлы, товары (1520)");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.TAX_HEAD_THREE), IncomeService.getFont(wb, IndexedColors.WHITE, true, null), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
//        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 2, 2));

        cell = row.createCell(3);
        cell.setCellValue("Проценты (6013)");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.TAX_HEAD_THREE), IncomeService.getFont(wb, IndexedColors.WHITE, true, null), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
//        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 3, 3));


        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);

        cell = row.createCell(0);
        cell.setCellValue("Сумма доходов");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
        for (int i = 1; i < 4; i++) {
            cell = row.createCell(i);
            cell.setCellValue(getAmount(listCode.get(i - 1),true));
            cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));

        }
        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);

        cell = row.createCell(0);
        cell.setCellValue("Сумма доходов, не подлежащих налогообложению");
//        cell.setCellStyle(IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.TAX_HEAD_THREE), null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
//        for (int i = 1; i < 4; i++) {
//            cell = row.createCell(i);
//            cell.setCellValue(getAmount(listCode.get(i - 1),true));
//            cell.setCellStyle(IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.TAX_HEAD_THREE), null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
//
//        }
        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);

        cell = row.createCell(0);
        cell.setCellValue("Сумма доходов, подлежащих налогообложению");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
        for (int i = 1; i < 4; i++) {
            cell = row.createCell(i);
            cell.setCellValue(getAmount(listCode.get(i - 1),true));
            cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));

        }
        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);

        cell = row.createCell(0);
        cell.setCellValue("Сумма налоговых вычетов");

        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);

        cell = row.createCell(0);
        cell.setCellValue("Сумма расходов");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
        for (int i = 1; i < 4; i++) {
            cell = row.createCell(i);
            cell.setCellValue(getAmount(listCode.get(i - 1),false));
            cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));

        }

        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        cell = row.createCell(0);
        cell.setCellValue("Налоговая база");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb,null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
        double amountAll = 0;
        for (int i = 1; i < 4; i++) {
            cell = row.createCell(i);
            double amount = getAmount(listCode.get(i - 1),true) + getAmount(listCode.get(i - 1),false);
            amountAll = amountAll + amount;
            cell.setCellValue(amount);
            cell.setCellStyle(IncomeService.getCellStyleColor(wb,null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));

        }
        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        cell = row.createCell(0);
        cell.setCellValue("Налоговая база итого");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, IncomeService.getFont(wb, true, (short) 12), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));

        cell = row.createCell(1);
        cell.setCellValue(amountAll);
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));

        rowNum = rowNum + 2;
        row = sheet.createRow(rowNum);
        cell = row.createCell(0);
        cell.setCellValue("Сумма налога исчисленная:");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));

        double percent = (amountAll > 2400000 ? 2400000 :amountAll) / 100 * 13;
        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        cell = row.createCell(0);
        cell.setCellValue("по ставке 13%");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));

        cell = row.createCell(1);
        cell.setCellValue(percent  );
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));

        double percentAll = percent;
        percent = (amountAll < 2400000 ? 0 :amountAll - 2400000) / 100 * 15;
        percentAll = percentAll + percent;

        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        cell = row.createCell(0);
        cell.setCellValue("по ставке 15%");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));

        cell = row.createCell(1);
        cell.setCellValue(percent  );
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));


        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        cell = row.createCell(0);
        cell.setCellValue("Сумма налога, уплаченная в ин. государствах, к зачету");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
        percent = getAmount(List.of("credit in"), true);
        cell = row.createCell(1);
        cell.setCellValue( percent );
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
        percentAll = percentAll - percent;

        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        cell = row.createCell(0);
        cell.setCellValue("Сумма налога к уплате");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));

        cell = row.createCell(1);
        cell.setCellValue( percentAll );
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));

        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        cell = row.createCell(0);
        cell.setCellValue("Сумма налога к возврату");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));

        rowNum = rowNum + 1;
        row = sheet.createRow(rowNum);
        cell = row.createCell(0);
        cell.setCellValue("Итого к уплате");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, IncomeService.getFont(wb,true,(short) 12), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));

        cell = row.createCell(1);
        cell.setCellValue( percentAll );
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, null, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));
        sheet.autoSizeColumn(0,true);
        sheet.autoSizeColumn(1,true);
        sheet.autoSizeColumn(2,true);
        sheet.autoSizeColumn(3,true);
        sheet.autoSizeColumn(4,true);
        sheet.autoSizeColumn(5,true);


    }

    public double getAmount(List<String> codeList, boolean plus) {
        return FinanceResultService.getAmount(codeList,plus);
    }
}
