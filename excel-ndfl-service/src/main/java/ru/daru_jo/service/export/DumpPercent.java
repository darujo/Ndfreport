package ru.daru_jo.service.export;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ru.daru_jo.entity.OrderAccount;
import ru.daru_jo.helper.ExcelHelper;
import ru.daru_jo.model.PercentModel;
import ru.daru_jo.service.IncomeService;
import ru.daru_jo.service.db.FinanceResultService;
import ru.daru_jo.service.db.PercentService;
import ru.daru_jo.service.db.ValuteService;
import ru.daru_jo.type.ColorImp;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class DumpPercent {
    private PercentService percentService;
    private ValuteService valuteService;

    @Autowired
    public void setPercentService(PercentService percentService) {
        this.percentService = percentService;
    }

    @Autowired
    public void setValuteService(ValuteService valuteService) {
        this.valuteService = valuteService;
    }

    private final Sort sort = Sort.by("orderAccount", "type", "date", "code");

    public void dump(Workbook wb, Sheet sheet, List<OrderAccount> orderAccountList, String year
//            , Map<String, List<ExpensesModel>> mapExpenses
    ) {
        Row row = sheet.createRow(0);
        IncomeService.addCell(
                row,
                0,
                String.format("Раздел 3. Доходы по процентам за период  01.01.%s - 31.12.%s", year, year),
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.HEAD), IncomeService.getFont(wb, IndexedColors.WHITE, true, null), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null)
                );
        sheet.addMergedRegion(new CellRangeAddress(0, 1, 0, 11));

        AtomicInteger rowNum = new AtomicInteger(3);
        orderAccountList.forEach(orderAccount ->
                dump(wb, sheet, rowNum, orderAccount
//                        , mapExpenses
                )
        );
        sheet.autoSizeColumn(5);
    }

    private void dump(Workbook wb, Sheet sheet, AtomicInteger rowNum, OrderAccount orderAccount
//            , Map<String, List<ExpensesModel>> mapExpenses
    ) {
        Row row = sheet.createRow(rowNum.get());
        IncomeService.addCell(
                row,
                0,
                String.format("Проценты, полученные в Interactive Brokers %s", orderAccount.getAccount()),
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.CATEGORY), IncomeService.getFont(wb, true, null), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null)
        );
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 11));
        rowNum.incrementAndGet();
        rowNum.incrementAndGet();
//        List<ExpensesModel> expensesModelList = mapExpenses.computeIfAbsent(orderAccount.getAccount(),s -> new ArrayList<>());
//        expensesModelList.addAll(
//        percentService.findAll(orderAccount, null, false, sort).stream().map(ExpensesModel::new).toList());
        double amount = dump(wb, sheet, rowNum, percentService.findAll(orderAccount, null, true, sort).stream().map(percent -> {
            PercentModel percentModel = new PercentModel(percent);
            valuteService.updateCurrObject(percentModel);
            return percentModel;
        }).toList());
        row = sheet.createRow(rowNum.incrementAndGet());
        IncomeService.addCell(
                row,
                0,
                "Итого:",
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.RESULT), IncomeService.getFont(wb, true, (short) 9), HorizontalAlignment.LEFT, VerticalAlignment.CENTER, null)
        );
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 4));
        IncomeService.addCell(
                wb,
                row,
                5,
                amount,
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.RESULT), IncomeService.getFont(wb, true, (short) 9), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null)
        );

    }

    public Double dump(Workbook wb, Sheet sheet, AtomicInteger rowNum, List<PercentModel> percentModelList) {
        String code = null;
        double amount = 0d;
        for (PercentModel percentModel : percentModelList) {
            if (code == null) {
                rowNum.set(createTableHead(wb, sheet, rowNum.get(), percentModel.getCode(), percentModel.getCurrencyName()));


            } else if (!code.equals(percentModel.getCode())) {

                rowNum.set(createTableHead(wb, sheet, rowNum.incrementAndGet(), percentModel.getCode(), percentModel.getCurrencyName()));
            }
            code = percentModel.getCode();
            int cellStartRow = 0;
            Row row = sheet.createRow(rowNum.getAndIncrement());
            IncomeService.addCell(wb, row, cellStartRow, percentModel.getTimestamp());
            cellStartRow++;

            IncomeService.addCell(wb, row, cellStartRow, percentModel.getAmountInCur(), IncomeService.getFontStyle(wb, (short) 9));
            cellStartRow++;

            IncomeService.addCell(row, cellStartRow, percentModel.getCurrencyCode() + "/" + percentModel.getCurrencyName(), IncomeService.getFontStyle(wb, (short) 9));
            cellStartRow++;

            IncomeService.addCell(wb, row, cellStartRow, percentModel.getCourse(), IncomeService.getFontStyle(wb, (short) 9));
            cellStartRow++;

            IncomeService.addCell(row, cellStartRow, "6013", IncomeService.getFontStyle(wb, (short) 9));
            cellStartRow++;
            amount = amount + percentModel.getAmount();
            IncomeService.addCell(wb, row, cellStartRow, percentModel.getAmount(), IncomeService.getFontStyle(wb, (short) 9));
            cellStartRow++;
            IncomeService.addCell(row, cellStartRow, ValuteService.getCountry(percentModel.getCurrencyCode()), IncomeService.getFontStyle(wb, (short) 9));
            FinanceResultService.addCode(percentModel.getTypeOfCode(), percentModel.getAmountInCur());

        }
        return amount;
    }

    private static @NonNull Integer createTableHead(Workbook wb, Sheet sheet, Integer rowNum, String code, String currency) {
        Row row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                String.format("%s (код страны %s)", code, currency),
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.TABLE_HEAD), IncomeService.getFont(wb, true, (short) 9))
        );
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 11));
        rowNum++;

        row = sheet.createRow(rowNum);
        IncomeService.addCell(
                row,
                0,
                "Выручка",
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.REVENUE), IncomeService.getFont(wb, (short) 9))
        );
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 6));

        IncomeService.addCell(
                row,
                7,
                "Налог удержан",
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.EXPENDITURE), IncomeService.getFont(wb, (short) 9))
        );
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 7, 11));
        rowNum++;

        IncomeService.createHead(sheet, rowNum, 0, new String[]{"Дата", "В валюте", "Валюта", "Курс", "Код", "В рублях", "Страна"}, IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.COLUMN_HEAD), IncomeService.getFont(wb, (short) 9)));
        IncomeService.createHead(sheet, rowNum, 7, new String[]{"Ставка", "В валюте", "Дата", "Курс", "В рублях"}, IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.COLUMN_HEAD), IncomeService.getFont(wb, (short) 9)));
        rowNum++;

        return rowNum;
    }
}
