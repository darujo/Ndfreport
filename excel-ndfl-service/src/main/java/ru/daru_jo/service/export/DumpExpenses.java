package ru.daru_jo.service.export;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ru.daru_jo.entity.OrderAccount;
import ru.daru_jo.helper.ExcelHelper;
import ru.daru_jo.model.ExpensesModel;
import ru.daru_jo.service.IncomeService;
import ru.daru_jo.service.db.*;
import ru.daru_jo.type.ColorImp;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class DumpExpenses {
    private ExpensesService expensesService;
    private ValuteService valuteService;

    @Autowired
    public void setExpensesService(ExpensesService expensesService) {
        this.expensesService = expensesService;
    }

    @Autowired
    public void setValuteService(ValuteService valuteService) {
        this.valuteService = valuteService;
    }

    private final Sort sort = Sort.by("orderAccount", "type", "date", "code");
    private static final String[] HEAD = new String[]{"Наименование", "Дата", "В валюте", "Валюта", "Курс", "В рублях"};
    public double dump(Workbook wb, Sheet sheet, List<OrderAccount> orderAccountList, String year, Map<String, List<ExpensesModel>> mapExpenses) {
        Row row = sheet.createRow(0);
        IncomeService.addCell(
                row,
                0,
                String.format("Раздел 4. Общие расходы за период 01.01.%s - 31.12.%s", year, year),
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.HEAD), IncomeService.getFont(wb, IndexedColors.WHITE, true, null), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null)
        );
        sheet.addMergedRegion(new CellRangeAddress(0, 2, 0, HEAD.length - 1));

        AtomicInteger rowNum = new AtomicInteger(3);
        AtomicReference<Double> amount = new AtomicReference<>((double) 0);
        orderAccountList.forEach(orderAccount ->
                amount.set(amount.get() + dump(wb, sheet, rowNum, orderAccount, mapExpenses.get(orderAccount.getAccount()) ))
        );

        rowNum.incrementAndGet();
        row = sheet.createRow(rowNum.incrementAndGet());
        IncomeService.addCell(
                row,
                0,
                "Итого:",
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.RESULT), IncomeService.getFont(wb,  true, (short) 9), HorizontalAlignment.LEFT, VerticalAlignment.CENTER, null)
        );
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 4));
        IncomeService.addCell(
                wb,
                row,
                5,
                amount.get(),
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.RESULT), IncomeService.getFont(wb,  true, (short) 9), HorizontalAlignment.RIGHT, VerticalAlignment.CENTER, null)
        );

        sheet.autoSizeColumn(0, true);
        sheet.autoSizeColumn(5, true);
        return amount.get();
    }

    private double dump(Workbook wb, Sheet sheet, AtomicInteger rowNum, OrderAccount orderAccount, List<ExpensesModel> expensesModelList) {
        Row row = sheet.createRow(rowNum.get());
        IncomeService.addCell(
                row,
                0,
                String.format("Общие расходы, понесенные в Interactive Brokers %s", orderAccount.getAccount()),
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.CATEGORY), IncomeService.getFont(wb, true, null), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null)
        );
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, HEAD.length - 1));
        AtomicReference<Double> amount = new AtomicReference<>((double) 0);
        dump(
                wb,
                sheet,
                rowNum,
                expensesService.findAll(orderAccount, null, sort).stream().map(expenses -> {
                    ExpensesModel expensesModel = new ExpensesModel(expenses);
                    valuteService.updateCurrObject(expensesModel);
                    amount.set(amount.get() + expensesModel.getAmount());
                    return expensesModel;
                }).toList()
        );

        // с листа сделки расходы без доходов
        if (expensesModelList != null) {
            dump(
                    wb,
                    sheet,
                    rowNum,
                    expensesModelList.stream().peek(expenses -> {

                        valuteService.updateCurrObject(expenses);
                        amount.set(amount.get() + expenses.getAmount());
                    }).toList()
            );
        }
        return amount.get();
    }

    public void dump(Workbook wb, Sheet sheet, AtomicInteger rowNum, List<ExpensesModel> expensesModelList) {
//        String code = null;

        for (ExpensesModel expensesModel : expensesModelList) {
//            if (code == null || !code.equals(expensesModel.getDescription()))
            {
                rowNum.set(createTableHead(wb, sheet, rowNum.incrementAndGet(), expensesModel.getDescription()));
            }
//            code = expensesModel.getDescription();
            int cellStartRow = 0;
            Row row = sheet.createRow(rowNum.incrementAndGet());
            IncomeService.addCell(row, cellStartRow, expensesModel.getDescription(), IncomeService.getFontStyle(wb, (short) 9));
            cellStartRow++;

            IncomeService.addCell(wb, row, cellStartRow, expensesModel.getTimestamp());
            cellStartRow++;

            IncomeService.addCell(wb, row, cellStartRow, expensesModel.getAmountInCur(), IncomeService.getFontStyle(wb, (short) 9));
            cellStartRow++;

            IncomeService.addCell(row, cellStartRow, expensesModel.getCurrencyCode() + "/" + expensesModel.getCurrencyName(), IncomeService.getFontStyle(wb, (short) 9));
            cellStartRow++;

            IncomeService.addCell(wb, row, cellStartRow, expensesModel.getCourse(), IncomeService.getFontStyle(wb, (short) 9));
            cellStartRow++;


            IncomeService.addCell(wb, row, cellStartRow, expensesModel.getAmount(), IncomeService.getFontStyle(wb, (short) 9));
            cellStartRow++;
            IncomeService.addCell(row, cellStartRow, expensesModel.getTypeOfCode(), IncomeService.getFontStyle(wb, (short) 9));


        }
    }

    private static @NonNull Integer createTableHead(Workbook wb, Sheet sheet, Integer rowNum, String code) {
//        rowNum++;
//        Row row = sheet.createRow(rowNum);
//        IncomeService.addCell(
//                row,
//                0,
//                code,
//                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.TABLE_HEAD), IncomeService.getFont(wb, true, (short) 9))
//        );
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, HEAD.length - 1));
        rowNum++;

        IncomeService.createHead(sheet, rowNum, 0, HEAD, IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.COLUMN_HEAD), IncomeService.getFont(wb, true, (short) 9)));


        return rowNum;
    }
}
