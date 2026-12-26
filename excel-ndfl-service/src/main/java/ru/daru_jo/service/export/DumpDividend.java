package ru.daru_jo.service.export;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ru.daru_jo.entity.Dividend;

import ru.daru_jo.entity.DividendTax;
import ru.daru_jo.entity.OrderAccount;
import ru.daru_jo.helper.ExcelHelper;
import ru.daru_jo.model.*;
import ru.daru_jo.service.IncomeService;
import ru.daru_jo.service.db.DividendService;
import ru.daru_jo.service.db.DividendTaxService;
import ru.daru_jo.service.db.FinanceResultService;
import ru.daru_jo.service.db.ValuteService;
import ru.daru_jo.type.ColorImp;

import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
public class DumpDividend {
    private DividendService dividendService;
    private DividendTaxService dividendTaxService;
    private ValuteService valuteService;

    @Autowired
    public void setDividendService(DividendService dividendService) {
        this.dividendService = dividendService;
    }

    @Autowired
    public void setDividendTaxService(DividendTaxService dividendTaxService) {
        this.dividendTaxService = dividendTaxService;
    }

    @Autowired
    public void setValuteService(ValuteService valuteService) {
        this.valuteService = valuteService;
    }


    public void dump(Workbook wb, Sheet sheet, List<OrderAccount> orderAccountList, String year, Map<String, List<ExpensesModel>> mapExpenses) {
        Row row = sheet.createRow(0);
        IncomeService.addCell(
                row,
                0,
                String.format("Раздел 2. Доходы по дивидендам за период 01.01.%s - 31.12.%s", year, year),
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.HEAD), IncomeService.getFont(wb, IndexedColors.WHITE, true, null), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null)
        );

        sheet.addMergedRegion(new CellRangeAddress(0, 1, 0, 13));
        Map<String, Map<String, Map<Timestamp, Map<String, DividendModel>>>> accountCurrencyDateCodeDividendMap = addDividend(orderAccountList, mapExpenses);
        AtomicInteger rowNum = new AtomicInteger(1);
        accountCurrencyDateCodeDividendMap.keySet().forEach(account -> dumpAccount(wb, sheet, rowNum, account, accountCurrencyDateCodeDividendMap.get(account)));
        sheet.autoSizeColumn(13, true);
    }

    private void dumpAccount(Workbook wb, Sheet sheet, AtomicInteger rowNum, String account, Map<String, Map<Timestamp, Map<String, DividendModel>>> currencyDateCodeDividendMap) {
        currencyDateCodeDividendMap.forEach((currency, dateCodeDividendModelMap) ->
                dumpCurrency(wb, sheet, rowNum, account, currency, currencyDateCodeDividendMap.get(currency)));
    }

    private void dumpCurrency(Workbook wb, Sheet sheet, AtomicInteger rowNum, String account, String currency, Map<Timestamp, Map<String, DividendModel>> dateCodeDividendModelMap) {
        rowNum.incrementAndGet();
        Row row = sheet.createRow(rowNum.incrementAndGet());

        CellStyle cellStyleResult = IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.RESULT), IncomeService.getFont(wb, true, (short) 9));
        IncomeService.addCell(row,
                0,
                String.format("Дивиденды, полученные в Interactive Brokers %s в валюте %s", account, currency),
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.CATEGORY), IncomeService.getFont(wb, true, null), HorizontalAlignment.CENTER, VerticalAlignment.CENTER, null));

        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 13));
        AtomicReference<Double> amount = new AtomicReference<>(0d);
        AtomicReference<Double> amountTax = new AtomicReference<>(0d);
        dateCodeDividendModelMap.keySet().forEach(timestamp -> {
            ResultRow resultRow = new ResultRow(rowNum.incrementAndGet());
            dumpDate(wb, sheet, rowNum, currency, dateCodeDividendModelMap.get(timestamp), resultRow);
            amount.set(amount.get() + resultRow.getRevenueAmount());
            amountTax.set(amountTax.get() + resultRow.getExpenditureAmount());
        });

        rowNum.incrementAndGet();
        row = sheet.createRow(rowNum.incrementAndGet());
        IncomeService.addCell(row,
                0,
                "Итого прибыль:",
                cellStyleResult);
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 2));

        IncomeService.addCell(
                wb,
                row,
                3,
                amount.get(),
                cellStyleResult);
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 3, 5));
        IncomeService.addCell(
                wb,
                row,
                6,
                amountTax.get(),
                cellStyleResult);

        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 6, 12));
        IncomeService.addCell(
                wb,
                row,
                13,
                amount.get() * 0.13 - amountTax.get(),
                cellStyleResult);
    }

    private void dumpDate(Workbook wb, Sheet sheet, AtomicInteger rowNum, String currency, Map<String, DividendModel> codeDividendModelMap, ResultRow resultRow) {
        codeDividendModelMap.forEach((code, dividendModel) ->
                dumpCode(wb, sheet, rowNum, code, currency, dividendModel, resultRow)
        );
    }

    private void dumpCode(Workbook wb, Sheet sheet, AtomicInteger rowNum, String code, String currency, DividendModel dividendModel, ResultRow resultRow) {
        Row row = sheet.createRow(rowNum.incrementAndGet());
        IncomeService.addCell(
                row,
                0,
                code + " (код страны " + currency + ")",
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.TABLE_HEAD), IncomeService.getFont(wb, true, (short) 9))
        );
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 13));

        row = sheet.createRow(rowNum.incrementAndGet());
        IncomeService.addCell(
                row,
                0,
                "Доход",
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.REVENUE), IncomeService.getFont(wb, (short) 9))
        );
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 6));
        IncomeService.addCell(
                row,
                7,
                "Налог удержан",
                IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.EXPENDITURE), IncomeService.getFont(wb, (short) 9))
        );

        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 7, 13));

        IncomeService.createHead(sheet, rowNum.incrementAndGet(), 0, new String[]{"Дата", "В валюте", "Валюта", "Курс", "Код", "В рублях", "Страна"}, IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.COLUMN_HEAD), IncomeService.getFont(wb, (short) 9)));
        IncomeService.createHead(sheet, rowNum.get(), 7, new String[]{"Ставка", "В валюте", "Дата", "Курс", "В рублях", "Подлежит зачету", "К уплате в РФ"}, IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.COLUMN_HEAD), IncomeService.getFont(wb, (short) 9)));
        Double amount = dumpDividendRevenue(wb, sheet, rowNum.incrementAndGet(), dividendModel.getDividendRevenueModel());
        Double amountTax = dumpDividendTax(wb, sheet, rowNum.get(), dividendModel);
        resultRow.setRevenueAmount(resultRow.getRevenueAmount() + amount);
        resultRow.setExpenditureAmount(resultRow.getExpenditureAmount() + amountTax);
    }


    private Double dumpDividendRevenue(Workbook wb, Sheet sheet, Integer rowNum, DividendRevenueModel dividendModel) {
        int cellStartRow = 0;
        Row row = sheet.getRow(rowNum);
        if (row == null) {
            row = sheet.createRow(rowNum);
        }
        IncomeService.addCell(wb, row, cellStartRow, dividendModel.getTimestamp());
        cellStartRow++;

        IncomeService.addCell(wb, row, cellStartRow, dividendModel.getAmountInCur(), IncomeService.getFontStyle(wb, (short) 9));
        cellStartRow++;

        IncomeService.addCell(row, cellStartRow, dividendModel.getCurrencyCode() + "/" + dividendModel.getCurrencyName(), IncomeService.getFontStyle(wb, (short) 9));
        cellStartRow++;

        IncomeService.addCell(wb, row, cellStartRow, dividendModel.getCourse(), IncomeService.getFontStyle(wb, (short) 9));
        cellStartRow++;

        IncomeService.addCell(row, cellStartRow, dividendModel.getTypeOf(), IncomeService.getFontStyle(wb, (short) 9));
        cellStartRow++;

        IncomeService.addCell(wb, row, cellStartRow, dividendModel.getAmount(), IncomeService.getFontStyle(wb, (short) 9));
        cellStartRow++;


        IncomeService.addCell(row, cellStartRow, dividendModel.getCountry(), IncomeService.getFontStyle(wb, (short) 9));
        FinanceResultService.addCode(dividendModel.getTypeOf(), dividendModel.getAmount());
        return dividendModel.getAmount();
    }

    private Double dumpDividendTax(Workbook wb, Sheet sheet, Integer rowNum, DividendModel dividendModel) {
        DividendTaxModel dividendTaxModel = dividendModel.getDividendTaxModel();
        if (dividendTaxModel== null){
            return 0.0;
        }
        int cellStartRow = 7;
        Row row = sheet.getRow(rowNum);
        if (row == null) {
            row = sheet.createRow(rowNum);
        }
        IncomeService.addCellPercent(wb, row, cellStartRow, dividendTaxModel.getAmount() / dividendModel.getDividendRevenueModel().getAmount(), IncomeService.getFontStyle(wb, (short) 9));
        cellStartRow++;

        IncomeService.addCell(wb, row, cellStartRow, dividendTaxModel.getAmountInCur(), IncomeService.getFontStyle(wb, (short) 9));
        cellStartRow++;

        IncomeService.addCell(wb, row, cellStartRow, dividendTaxModel.getTimestamp());
        cellStartRow++;


        IncomeService.addCell(wb, row, cellStartRow, dividendTaxModel.getCourse(), IncomeService.getFontStyle(wb, (short) 9));
        cellStartRow++;

        IncomeService.addCell(wb, row, cellStartRow, dividendTaxModel.getAmount(), IncomeService.getFontStyle(wb, (short) 9));
        cellStartRow++;
        FinanceResultService.addCode(dividendModel.getDividendRevenueModel().getTypeOf(), -1 * dividendTaxModel.getAmount());
        double taxPay = dividendModel.getDividendRevenueModel().getAmount() * 0.1 >= dividendTaxModel.getAmount()
                ?
                dividendTaxModel.getAmount()
                :
                dividendModel.getDividendRevenueModel().getAmount() * 0.1;

        IncomeService.addCell(wb, row, cellStartRow, taxPay, IncomeService.getFontStyle(wb, (short) 9));
        FinanceResultService.addCode("credit in", taxPay);
        double tax = dividendModel.getDividendRevenueModel().getAmount() * 0.13 - taxPay;
        cellStartRow++;
        IncomeService.addCell(wb, row, cellStartRow, tax, IncomeService.getFontStyle(wb, (short) 9));
        FinanceResultService.addCode("payment", tax);
        return taxPay;
    }

    private Map<String, Map<String, Map<Timestamp, Map<String, DividendModel>>>> addDividend(List<OrderAccount> orderAccountList, Map<String, List<ExpensesModel>> mapExpenses) {
        Map<String, Map<String, Map<Timestamp, Map<String, DividendModel>>>> accountCurrencyCodeDividendMap = new LinkedHashMap<>();
        orderAccountList.forEach(orderAccount ->{
            List<ExpensesModel> expensesModelList = mapExpenses.computeIfAbsent(orderAccount.getAccount(), s -> new ArrayList<>());
                Map<String, Map<Date, List<DividendTax>>> mapCodeDateDivTax = getDividendTaxModel(orderAccount);
                dividendService.findAll(orderAccount, Sort.by("orderAccount", "date", "code")).forEach(dividend -> {
                    Map<String, DividendModel> codeDividendMap = accountCurrencyCodeDividendMap
                            .computeIfAbsent(orderAccount.getAccount(), s -> new LinkedHashMap<>())
                            .computeIfAbsent(dividend.getCurrency(), s -> new LinkedHashMap<>())
                            .computeIfAbsent(dividend.getDate(), timestamp -> new LinkedHashMap<>());
                    DividendModel div = codeDividendMap.get(dividend.getCode());
                    if (div == null) {
                        codeDividendMap.put(dividend.getCode(),
                                new DividendModel(
                                        dividend.getCurrency(),
                                        dividend.getCode(),
                                        getDividendRevenueModel(dividend),
                                        getDividendTaxModel(mapCodeDateDivTax, dividend))
                        );
                    } else {
                        if (div.getCode().equals(dividend.getCode()) && dividend.getDate().equals(div.getDividendRevenueModel().getTimestamp())) {
                            div.getDividendRevenueModel().addAmountInCur(dividend.getAmount());
                        } else {
                            log.error("тикет {} в две даты {} и {}", dividend.getCode(), dividend.getDate(), div.getDividendRevenueModel().getTimestamp());
                        }
                    }
                });
            mapCodeDateDivTax.forEach((account, dateListMap) ->
                    dateListMap.forEach((date, dividendTaxes) -> dividendTaxes.forEach(dividendTax ->  expensesModelList.add(new ExpensesModel(dividendTax)))));
        });
        return accountCurrencyCodeDividendMap;
    }

    private DividendRevenueModel getDividendRevenueModel(Dividend dividend) {
        DividendRevenueModel dividendRevenueModel = new DividendRevenueModel(
                dividend.getCode(),
                dividend.getDate(),
                dividend.getAmount(),
                dividend.getCurrency(),
                dividend.getCountry(),
                "1010");
        valuteService.updateCurrObject(dividendRevenueModel);
        return dividendRevenueModel;
    }

    private Map<String, Map<Date, List<DividendTax>>> getDividendTaxModel(OrderAccount orderAccount) {
        Map<String, Map<Date, List<DividendTax>>> mapDivTax = new HashMap<>();
        dividendTaxService
                .findAll(orderAccount, null, null, Sort.by("orderAccount", "code", "date"))
                .forEach(dividendTax -> {
                            List<DividendTax> list = mapDivTax
                                    .computeIfAbsent(dividendTax.getCode(), s -> new HashMap<>())
                                    .computeIfAbsent(dividendTax.getDate(), date -> new ArrayList<>());
                            list.add(dividendTax);
                        }
                );
        return mapDivTax;
    }

    private DividendTaxModel getDividendTaxModel(Map<String, Map<Date, List<DividendTax>>> mapDivTax, Dividend dividend) {
        Map<Date,List<DividendTax>> mapDateDivTax = mapDivTax.get(dividend.getCode());
        if(mapDateDivTax != null) {
            List<DividendTax> listDivTax = mapDateDivTax.get(dividend.getDate());
            if (listDivTax != null) {
                AtomicReference<Double> amount = new AtomicReference<>(0d);
                listDivTax.forEach(dividendTax ->
                                amount.set(amount.get() + dividendTax.getAmount()));
                amount.set(amount.get() * -1);
                DividendTaxModel dividendRevenueModel = new DividendTaxModel(
                        dividend.getCode(),
                        dividend.getDate(),
                        amount.get(),
                        dividend.getCurrency());
                valuteService.updateCurrObject(dividendRevenueModel);
                mapDateDivTax.put(dividend.getDate(), null);
                return dividendRevenueModel;

            }

        }
        return null;
    }


}
