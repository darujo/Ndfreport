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
import ru.daru_jo.helper.StyleSaver;
import ru.daru_jo.model.*;
import ru.daru_jo.service.IncomeService;
import ru.daru_jo.service.db.DividendService;
import ru.daru_jo.service.db.DividendTaxService;
import ru.daru_jo.service.db.FinanceResultService;
import ru.daru_jo.service.db.ValuteService;
import ru.daru_jo.type.StyleImp;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
public class DumpDividend {
    private DividendService dividendService;
    private DividendTaxService dividendTaxService;
    private ValuteService valuteService;

    String[] HEAD_REVENUE = new String[]{"Дата", "В валюте", "Валюта", "Курс", "Код", "В рублях", "Страна"};
    String[] HEAD_EXPENDITURE = new String[]{"Ставка", "В валюте", "Дата", "Курс", "В рублях"};
    String[] HEAD_RF = new String[]{"По ставке 13%", "По ставке 15%", "Подлежит зачету", "К доплате в РФ"};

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
                StyleSaver.getStyle(wb, StyleImp.HEAD)
        );

        sheet.addMergedRegion(new CellRangeAddress(0, 1, 0, 15));
        Map<String, Map<String, Map<LocalDate, Map<String, DividendModel>>>> accountCurrencyDateCodeDividendMap = addDividend(orderAccountList, mapExpenses);
        AtomicInteger rowNum = new AtomicInteger(1);
        AtomicReference<Double> lim = new AtomicReference<>(2400000.0);

        accountCurrencyDateCodeDividendMap.keySet().forEach(account -> dumpAccount(wb, sheet, rowNum, account, accountCurrencyDateCodeDividendMap.get(account), lim));
        if (lim.get() >= 0) {
            sheet.setColumnHidden(13, true);
        }
        for (int i = 0; i < 12; i++) {
            sheet.autoSizeColumn(i, true);
        }
//        } else {
//            sheet.setColumnWidth(1, 7 * 256);
//            for (int i = 2; i < 12; i++) {
//                if (i != 8) {
//                    sheet.autoSizeColumn(i, true);
//                }
//            }
//            sheet.setColumnWidth(8, 7 * 256);
//        }
//        sheet.setColumnWidth(12, 6 * 256);
        sheet.setColumnWidth(12, 10 * 256);
        sheet.setColumnWidth(13, 10 * 256);
        sheet.setColumnWidth(14, 9 * 256);
        sheet.setColumnWidth(15, 9 * 256);
    }

    private void dumpAccount(Workbook wb, Sheet sheet, AtomicInteger rowNum, String account, Map<String, Map<LocalDate, Map<String, DividendModel>>> currencyDateCodeDividendMap, AtomicReference<Double> lim) {
        currencyDateCodeDividendMap.forEach((currency, dateCodeDividendModelMap) ->
                dumpCurrency(wb, sheet, rowNum, account, currency, currencyDateCodeDividendMap.get(currency), lim));
    }

    private void dumpCurrency(Workbook wb, Sheet sheet, AtomicInteger rowNum, String account, String currency, Map<LocalDate, Map<String, DividendModel>> dateCodeDividendModelMap, AtomicReference<Double> lim) {
        rowNum.incrementAndGet();
        Row row = sheet.createRow(rowNum.incrementAndGet());

        CellStyle cellStyleResult = StyleSaver.getStyle(wb, StyleImp.RESULT);
        IncomeService.addCell(row,
                0,
                String.format("Дивиденды, полученные в Interactive Brokers %s в валюте %s", account, currency),
                StyleSaver.getStyle(wb,StyleImp.CATEGORY)
        );

        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 15));
        AtomicReference<Double> amount = new AtomicReference<>(0d);
        AtomicReference<Double> amountTax = new AtomicReference<>(0d);
        AtomicReference<Double> amountPay = new AtomicReference<>(0d);
        dateCodeDividendModelMap.keySet().forEach(timestamp -> {
            ResultRow resultRow = new ResultRow(rowNum.incrementAndGet());
            dumpDate(wb, sheet, rowNum, currency, dateCodeDividendModelMap.get(timestamp), lim, resultRow);
            amount.set(amount.get() + resultRow.getRevenueAmount());
            amountTax.set(amountTax.get() + resultRow.getExpenditureAmount());
            amountPay.set(amountPay.get() +resultRow.getPayAmount() );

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

        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 6, 14));
        IncomeService.addCell(
                wb,
                row,
                15,
                amountPay.get(),
                cellStyleResult);
    }

    private void dumpDate(Workbook wb, Sheet sheet, AtomicInteger rowNum, String currency, Map<String, DividendModel> codeDividendModelMap, AtomicReference<Double> lim, ResultRow resultRow) {
        codeDividendModelMap.forEach((code, dividendModel) ->
                dumpCode(wb, sheet, rowNum, code, currency, dividendModel, lim, resultRow)
        );
    }

    private void dumpCode(Workbook wb, Sheet sheet, AtomicInteger rowNum, String code, String currency, DividendModel dividendModel, AtomicReference<Double> lim, ResultRow resultRow) {
        Row row = sheet.createRow(rowNum.incrementAndGet());
        IncomeService.addCell(
                row,
                0,
                code + " (код страны " + currency + ")",
                StyleSaver.getStyle(wb,StyleImp.TABLE_HEAD)
        );
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 15));

        row = sheet.createRow(rowNum.incrementAndGet());
        IncomeService.addCell(
                row,
                0,
                "Доход",
                StyleSaver.getStyle(wb, StyleImp.REVENUE)
        );
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 6));
        IncomeService.addCell(
                row,
                7,
                "Налог удержан",
                StyleSaver.getStyle(wb, StyleImp.EXPENDITURE)
        );

        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 7, 11));
        IncomeService.addCell(
                row,
                12,
                "Расчет налога в РФ (в рублях)",
                StyleSaver.getStyle(wb, StyleImp.DIVIDEND_RF)
        );

        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 12, 15));

        IncomeService.createHead(sheet, rowNum.incrementAndGet(), 0, HEAD_REVENUE, StyleSaver.getStyle(wb, StyleImp.COLUMN_HEAD_REVENUE));
        IncomeService.createHead(sheet, rowNum.get(), 7, HEAD_EXPENDITURE, StyleSaver.getStyle(wb, StyleImp.COLUMN_HEAD_REVENUE));
        IncomeService.createHead(sheet, rowNum.get(), 12, HEAD_RF, StyleSaver.getStyle(wb,StyleImp.DIVIDEND_COLUMN_HEAD_RF));
        Double amount = dumpDividendRevenue(wb, sheet, rowNum.incrementAndGet(), dividendModel.getDividendRevenueModel());
        dumpDividendTax(wb, sheet, rowNum.get(), dividendModel);

        dumpDividendFR(wb, sheet, rowNum, dividendModel, lim,resultRow);
        resultRow.setRevenueAmount(resultRow.getRevenueAmount() + amount);
//        resultRow.setExpenditureAmount(resultRow.getExpenditureAmount() + amountTax);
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

    private Double round0(Double amount) {
        if (amount == null) {
            return null;
        }
        return (double) Math.round(amount);
    }

    private void dumpDividendTax(Workbook wb, Sheet sheet, Integer rowNum, DividendModel dividendModel) {
        DividendTaxModel dividendTaxModel = dividendModel.getDividendTaxModel();
//        if (dividendTaxModel== null){
//            dividendTaxModel = dividendTaxModelEmpty;
//        }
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

        FinanceResultService.addCode("DivTax", dividendTaxModel.getAmount());
    }

    private void dumpDividendFR(Workbook wb, Sheet sheet, AtomicInteger rowNum, DividendModel dividendModel, AtomicReference<Double> taxLimit,ResultRow resultRow) {
        DividendTaxModel dividendTaxModel = dividendModel.getDividendTaxModel();
        double amount = dividendModel.getDividendRevenueModel().getAmount();
        double taxPay13 = 0.0;
        double taxPay = 0.0;
        Row rowRes = null;
        double tax =0.0;
        if (taxLimit.get() > 0) {
            int cellStartRow = 12;
            Row row = sheet.getRow(rowNum.get());
            if (row == null) {
                row = sheet.createRow(rowNum.get());
            }
//            IncomeService.addCellPercent(wb, row, cellStartRow, 0.13, IncomeService.getFontStyle(wb, (short) 9));
//            cellStartRow++;
            double base = amount > taxLimit.get() ? taxLimit.get() : amount;
            taxPay13 = base * 0.13;
            taxPay13 = round0(taxPay13);
            IncomeService.addCell(wb, row, cellStartRow, taxPay13, IncomeService.getFontStyle(wb, (short) 9));

            amount = amount - base;
            if (amount == 0) {

                taxPay = taxPay13 >= dividendTaxModel.getAmount()
                        ?
                        dividendTaxModel.getAmount()
                        :
                        taxPay13;

                cellStartRow = cellStartRow + 2;
                taxPay = round0(taxPay);
                IncomeService.addCell(wb, row, cellStartRow, taxPay, IncomeService.getFontStyle(wb, (short) 9));
                FinanceResultService.addCode("credit in", taxPay);
                tax = taxPay13 - taxPay;
                cellStartRow++;
                IncomeService.addCell(wb, row, cellStartRow, round0(tax), IncomeService.getFontStyle(wb, (short) 9));
                FinanceResultService.addCode("payment", tax);
            } else {
                rowRes = row;
            }

        }
        if (amount > 0) {
            int cellStartRow = 13;
            Row row;
            if (rowRes != null) {
                rowNum.incrementAndGet();
                row = rowRes;
            } else {

                row = sheet.getRow(rowNum.get());
                if (row == null) {
                    row = sheet.createRow(rowNum.get());
                }
                rowRes = row;
            }

//            IncomeService.addCellPercent(wb, row, cellStartRow, 0.15, IncomeService.getFontStyle(wb, (short) 9));
//            double base = amount > taxLimit.get() ? taxLimit.get() : amount;
//            cellStartRow = cellStartRow + 1;
            double taxPay15 = amount * 0.15;
            taxPay15 = round0(taxPay15);
            IncomeService.addCell(wb, row, cellStartRow, taxPay15, IncomeService.getFontStyle(wb, (short) 9));
            cellStartRow++;

            taxPay = taxPay13 + taxPay15 >= dividendTaxModel.getAmount()
                    ?
                    dividendTaxModel.getAmount()
                    :
                    taxPay13 + taxPay15;

            taxPay = round0(taxPay);
            IncomeService.addCell(wb, rowRes, cellStartRow, taxPay, IncomeService.getFontStyle(wb, (short) 9));
            FinanceResultService.addCode("credit in", taxPay);
            tax = taxPay13 + taxPay15 - taxPay;
            cellStartRow++;
            tax = round0(tax);
            IncomeService.addCell(wb, rowRes, cellStartRow, round0(tax), IncomeService.getFontStyle(wb, (short) 9));
            FinanceResultService.addCode("payment", tax);
        }


        taxLimit.set(taxLimit.get() - dividendModel.getDividendRevenueModel().

                getAmount());
        resultRow.setExpenditureAmount(resultRow.getExpenditureAmount() + taxPay);
        resultRow.setPayAmount(resultRow.getPayAmount() + tax);


    }

    private Map<String, Map<String, Map<LocalDate, Map<String, DividendModel>>>> addDividend(List<OrderAccount> orderAccountList, Map<String, List<ExpensesModel>> mapExpenses) {
        Map<String, Map<String, Map<LocalDate, Map<String, DividendModel>>>> accountCurrencyCodeDividendMap = new LinkedHashMap<>();
        orderAccountList.forEach(orderAccount -> {
            List<ExpensesModel> expensesModelList = mapExpenses.computeIfAbsent(orderAccount.getAccount(), s -> new ArrayList<>());
            Map<String, Map<LocalDate, List<DividendTax>>> mapCodeDateDivTax = getDividendTaxModel(orderAccount);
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
                    dateListMap.forEach((date, dividendTaxes) -> {
                        if (dividendTaxes != null) {
                            dividendTaxes.forEach(dividendTax -> expensesModelList.add(new ExpensesModel(dividendTax)));
                        }
                    })
            );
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

    private Map<String, Map<LocalDate, List<DividendTax>>> getDividendTaxModel(OrderAccount orderAccount) {
        Map<String, Map<LocalDate, List<DividendTax>>> mapDivTax = new HashMap<>();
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

    private DividendTaxModel getDividendTaxModel(Map<String, Map<LocalDate, List<DividendTax>>> mapDivTax, Dividend dividend) {
        Map<LocalDate, List<DividendTax>> mapDateDivTax = mapDivTax.get(dividend.getCode());
        if (mapDateDivTax != null) {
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
        return DividendTaxModel.getEmpty();
    }


}
