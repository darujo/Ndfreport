package ru.daru_jo.service.export;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.daru_jo.entity.*;
import ru.daru_jo.helper.StyleSaver;
import ru.daru_jo.model.*;
import ru.daru_jo.service.IncomeService;
import ru.daru_jo.service.db.*;
import ru.daru_jo.type.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@Service
@Slf4j
public class DumpDeal {
    private RevenueService revenueService;
    private ExpenditureService expenditureService;
    private ValuteService valuteService;
    private BondService bondService;

    public void dump(Workbook wb, Sheet sheet, Move move, String year, double amount) {
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0);
        cell.setCellValue(String.format("Раздел 1. Доходы от операций с ценными бумагами и иными финансовыми инструментами за период 01.01.%s - 31.12.%s ", year, year));
        cell.setCellStyle(StyleSaver.getStyle(wb, StyleImp.HEAD));
        sheet.addMergedRegion(new CellRangeAddress(0, 2, 0, 17));
        row = sheet.createRow(3);
        cell = row.createCell(0);
        cell.setCellValue("Обращаем внимание на то, что при отражении сумм комиссии на покупку и продажу ЦБ и ПФИ справочно напротив сумм комиссии в расчетной таблице указано количество. Показатель \"количество\" для комиссии является справочным, т.к. сумма комиссии по покупке указана с учетом пропорционального распределения от общей суммы комиссии на покупку.");
        cell.setCellStyle(IncomeService.getCellStyleColor(wb, null, IncomeService.getFont(wb, (short) 9), HorizontalAlignment.LEFT, VerticalAlignment.CENTER, true));
        sheet.addMergedRegion(new CellRangeAddress(3, 5, 0, 17));

        dump(wb, sheet, move.getMapDeal()
                , amount, move.getAmount()
        );
        sheet.setColumnWidth(17, 13 * 256);
    }

    public Move addMove(List<OrderAccount> orderAccountList) {
        Map<String, Map<String, Map<String, Deal>>> mapDealLong = new LinkedHashMap<>();
        Map<String, Map<String, Map<String, Deal>>> mapDealShort = new LinkedHashMap<>();
        AtomicReference<Double> amount = new AtomicReference<>(0d);
        AtomicInteger count = new AtomicInteger();
        orderAccountList.forEach(orderAccount -> {
            // LONG
            List<Revenue> revenueList = revenueService.findAll(orderAccount, OperationType.SALE_LONG.toString());
            count.set(count.get() + revenueList.size());
            List<RevenueLink> revenueLinkList = Collections.synchronizedList(new ArrayList<>());
            revenueList
                    .stream()
                    // TODO Вернуть сделки с валютами
                    .filter(revenue -> !revenue.getType().equals(AssetType.FOREX.toString()))
                    .forEach(revenue ->
                            revenueLinkList.add(new RevenueLink(revenue, addRevenue(orderAccount, revenue, amount, mapDealLong)))
                    );

            OperationType operType = OperationType.BUY_LONG;
            OperationType finalOperTypeLong = operType;
            expenditureService.findAll(orderAccount, operType.toString(),true).forEach(expenditure -> addMoveAndMinus(expenditure, finalOperTypeLong, orderAccount.getAccount(), mapDealLong));

            // SHORT
            revenueList = revenueService.findAll(orderAccount, OperationType.SALE_SHORT.toString());
            count.set(count.get() + revenueList.size());
            revenueList
                    .stream()
                    // TODO Вернуть сделки с валютами
                    .filter(revenue -> !revenue.getType().equals(AssetType.FOREX.toString()))
                    .forEach(revenue ->
                            revenueLinkList.add(new RevenueLink(revenue, addRevenue(orderAccount, revenue, amount, mapDealShort)))
                    );

            operType = OperationType.BUY_SHORT;
            OperationType finalOperTypeShort = operType;
            expenditureService.findAll(orderAccount, operType.toString(),true).forEach(expenditure -> addMoveAndMinus(expenditure, finalOperTypeShort, orderAccount.getAccount(), mapDealShort));

            List<String> expenditureTypes = new ArrayList<>();
            List<Bond> bondList;
            expenditureTypes.add(OperationType.COUPON_NKD_MINUS.toString());
            expenditureTypes.add(OperationType.BOND_CLOSED_LOT.toString());

            bondList = bondService.findAll(orderAccount, expenditureTypes);
            bondList.forEach(couponNKDMinus -> {
                Movement expenditureModel = getExpenditureModel(couponNKDMinus);
                addMoveAndMinus(expenditureModel, OperationType.valueOf(couponNKDMinus.getType()), orderAccount.getAccount(), mapDealLong);

            });

            // Добавим доходы к которым не привязываем расходы
            List<String> revenueTypes = List.of(OperationType.COUPON_PAYMENT.toString(), OperationType.COUPON_NKD.toString());
            addBondRevenue(orderAccount, amount, revenueTypes, mapDealLong);

            revenueLinkList.forEach(revenueLink -> addMove(revenueLink.revenue(), revenueLink.revenueModel(), OperationType.COMMISSION_SALE));

//            percentService.findAll(orderAccount, null, false).forEach(percent ->{
//                PercentModel model = new PercentModel(percent);
//                model.setAmountInCur(-1 * model.getAmountInCur());
//                addMoveAndMinus(
//                            model, OperationType.COUPON_NKD_MINUS, orderAccount.getAccount(), mapDeal);});
        });
        mapDealShort.forEach((account, stringMapMap) ->
                stringMapMap.forEach((category, stringDealMap) ->
                        stringDealMap.forEach((companyName, deal) -> {
                                    Deal dealLong = mapDealLong
                                            .computeIfAbsent(account, s -> new LinkedHashMap<>())
                                            .computeIfAbsent(category, k -> new LinkedHashMap<>())
                                            .computeIfAbsent(companyName, k -> deal);

                                    if (dealLong != deal) {
                                        dealLong.getRevenueList().addAll(deal.getRevenueList());
                                        dealLong.getExpenditureModelNotRevenueList().addAll(deal.getExpenditureModelNotRevenueList());
                                    }
                                }
                                )));
        return new Move(mapDealLong, amount.get());
    }

    private void addBondRevenue(OrderAccount orderAccount, AtomicReference<Double> amount, List<String> revenueTypes, Map<String, Map<String, Map<String, Deal>>> mapDeal) {
        List<Bond> bondList = bondService.findAll(orderAccount, revenueTypes);
        bondList.forEach(coupon ->
                addRevenue(orderAccount, AssetType.BONDS.getType().toString(), coupon.getCode(), getRevenueModel(coupon), amount, mapDeal,null)

        );
    }

    private CouponModel getExpenditureModel(Bond bond) {
        return new CouponModel(bond);
    }

    public RevenueModel getRevenueModel(Bond bond) {
        AssetType assetType = AssetType.BONDS;
        OperationType operation = OperationType.valueOf(bond.getType());
        return new RevenueModel(operation, bond.getDate(), null, null, bond.getCurrency(), Integer.toString(assetType.getRevenueCode()), operation.getText(), bond.getAmount());
    }

    private @NonNull RevenueModel addRevenue(OrderAccount orderAccount, Revenue revenue, AtomicReference<Double> amount, Map<String, Map<String, Map<String, Deal>>> mapDeal) {
        return addRevenue(orderAccount, revenue.getCategory(), revenue.getCompanyName(), getRevenueModel(revenue, OperationType.valueOf(revenue.getOperationType())  ), amount, mapDeal, revenue.getId());
    }

    private @NonNull RevenueModel addRevenue(OrderAccount orderAccount, String category, String companyName, RevenueModel revenueModel, AtomicReference<Double> amount, Map<String, Map<String, Map<String, Deal>>> mapDeal, Long revenueId) {
        valuteService.updateCurrObject(revenueModel);
        amount.set(amount.get() + revenueModel.getAmount());
        Map<String, Deal> dealList = mapDeal
                .computeIfAbsent(orderAccount.getAccount(), s -> new LinkedHashMap<>())
                .computeIfAbsent(category, k -> new LinkedHashMap<>());
        Deal deal = dealList.computeIfAbsent(companyName, k -> new Deal(companyName, new LinkedList<>()));

        deal.getRevenueList().add(revenueModel);
        if( revenueId != null) {
            expenditureService.findAll(orderAccount, null, revenueId).forEach(expenditure -> revenueModel.addExpenditure(getExpenditureModel(expenditure,OperationType.valueOf(expenditure.getOperationType()) )));

        }
        return revenueModel;
    }

    private void addMoveAndMinus(Movement movement, OperationType operationType, String account, Map<String, Map<String, Map<String, Deal>>> mapDeal) {

        ExpenditureModel expenditureModel = getExpenditureModel(movement, operationType);

        if (expenditureModel != null) {
            valuteService.updateCurrObject(expenditureModel);
            Map<String, Deal> dealList = mapDeal
                    .computeIfAbsent(account, s -> new LinkedHashMap<>())
                    .computeIfAbsent(movement.getCategory(), k -> new LinkedHashMap<>());
            Deal deal = dealList.computeIfAbsent(movement.getCompanyName(), k -> new Deal(movement.getCompanyName(), new LinkedList<>()));
            for (RevenueModel revenueModel : deal.getRevenueList()) {
                if (expenditureModel.getQuantityDistributed() == null || revenueModel.getQuantityDistributed() == null || revenueModel.getQuantityDistributed() > 0 && (!revenueModel.getTimestamp().isBefore(expenditureModel.getTimestamp()))) {
                    Double quantityDistributed = expenditureModel.getQuantityDistributed();
                    addExpenditureAndMinus(revenueModel, expenditureModel);
                    if (quantityDistributed != null && quantityDistributed > expenditureModel.getQuantityDistributed()) {
                        ExpenditureModel commissionModel = getExpenditureModel(movement, OperationType.COMMISSION_BUY, (quantityDistributed - expenditureModel.getQuantityDistributed()) / expenditureModel.getQuantity());
                        if (commissionModel != null) {
                            valuteService.updateCurrObject(commissionModel);
                            revenueModel.addExpenditure(commissionModel);
                        }

                    }
                }
                if (expenditureModel.getQuantityDistributed() == null || expenditureModel.getQuantityDistributed().equals(0d)) {
                    expenditureModel = null;
                    break;
                }


            }
            if (expenditureModel != null) {
                deal.addExpenditureModelNotRevenue(expenditureModel);
            }
        }
    }

    public void addExpenditureAndMinus(RevenueModel revenueModel, ExpenditureModel expenditureModel) {
        if (expenditureModel.getQuantityDistributed() == null || revenueModel.getQuantityDistributed() == null || revenueModel.getQuantityDistributed() > 0) {
            ExpenditureModel expenditureModelAdd = expenditureModel;
            if (expenditureModel.getQuantity() != null) {
                Double quantity = revenueModel.useQuantity(expenditureModel.getQuantity());
                expenditureModel.useQuantity(quantity);
                if (expenditureModel.getQuantityDistributed() > 0) {
                    if (expenditureModel.getPrice() == null) {
                        log.error("Цена пустая");
                    }
                    expenditureModelAdd = new ExpenditureModel(expenditureModel.getOperationType(),
                            expenditureModel.getTimestamp(),
                            expenditureModel.getPrice(),
                            expenditureModel.getQuantity()
//                                    - expenditureModel.getQuantityDistributed()
                            ,
                            expenditureModel.getCurrencyName(),
                            expenditureModel.getCode(),
                            expenditureModel.getTypeOf(),
                            expenditureModel.getAmountInCur());
                    expenditureModel.useQuantity(expenditureModelAdd.getQuantity());
                    valuteService.updateCurrObject(expenditureModelAdd);
                }
            }
            revenueModel.getExpenditureModelList().add(expenditureModelAdd);
        }

    }

    private void addMove(Movement movement, RevenueModel revenueModel, OperationType operationType) {
        ExpenditureModel expenditureModel = getExpenditureModel(movement, operationType);
        if (expenditureModel != null) {
            valuteService.updateCurrObject(expenditureModel);
            revenueModel.addExpenditure(expenditureModel);
        }
    }

    private void dump(Workbook wb, Sheet sheet, Map<String, Map<String, Map<String, Deal>>> mapDeal, double amountRevenue, double amountExpenses) {
        AtomicInteger rowNum = new AtomicInteger(6);
        AtomicReference<Double> revenueAmount = new AtomicReference<>(0d);
        AtomicReference<Double> expenditureAmount = new AtomicReference<>(0d);
        mapDeal.forEach((account, stringMapMap) -> {
            ResultRow resultRow = dump(wb, sheet, rowNum, stringMapMap, account == null ? "без счета" : account, amountRevenue, amountExpenses);
            revenueAmount.set(revenueAmount.get() + resultRow.getRevenueAmount());
            expenditureAmount.set(expenditureAmount.get() + resultRow.getExpenditureAmount());

        });


        createResult(wb, sheet, rowNum.incrementAndGet(), 0, "Доход по операциям", revenueAmount.get(), StyleSaver.getStyle(wb, StyleImp.RESULT));
        createResult(wb, sheet, rowNum.incrementAndGet(), 0, "Расход по операциям ", expenditureAmount.get(), StyleSaver.getStyle(wb, StyleImp.RESULT));
        createResult(wb, sheet, rowNum.incrementAndGet(), 0, "Итого прибыль/убыток по операциям", revenueAmount.get() - expenditureAmount.get(), StyleSaver.getStyle(wb, StyleImp.RESULT));


    }

    private ResultRow dump(Workbook wb, Sheet sheet, AtomicInteger rowNum, Map<String, Map<String, Deal>> mapDeal, String account, double amountRevenue, double amountExpenses) {
        ResultRow resultRowTotal = new ResultRow();
        mapDeal.forEach((category, dealMap) -> {
            Row rowCat = sheet.createRow(rowNum.get());
            Cell cellComp = rowCat.createCell(0);
            String categoryName = DealType.valueOf(category).getName().replace("#acct#", account);
            cellComp.setCellValue(categoryName);
            cellComp.setCellStyle(StyleSaver.getStyle(wb, StyleImp.CATEGORY));
            sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 17));

            rowNum.set(rowNum.get() + 2);
            ResultRow resultRow = new ResultRow(rowNum.get());

            dealMap.values().forEach(deal -> {
                deal.getRevenueList().forEach(revenueModel -> {
//                    valuteService.updateCurrObject(revenueModel);

                    /*------ Общие расходы добавим в сделки ---------------*/
                    if (amountExpenses != 0) {
                        ExpenditureModel expenditureModel = new ExpenditureModel(OperationType.EXPENSES, Integer.toString(AssetType.STOCKS.getGeneralExpenses()), amountRevenue * (revenueModel.getAmount() / amountExpenses));
                        revenueModel.getExpenditureModelList().add(
                                expenditureModel
                        );
                    }
                });
                deal.getExpenditureModelNotRevenueList().forEach(expenditureModel ->
                        valuteService.updateCurrObject(expenditureModel));
            });
            dump(wb, sheet, resultRow, dealMap.values().stream().toList());
            createResult(wb, sheet, resultRow.getRow(), 0, "Доход по операциям с " + categoryName, resultRow.getRevenueAmount(), StyleSaver.getStyle(wb, StyleImp.RESULT));
            createResult(wb, sheet, resultRow.getRow() + 1, 0, "Расход по операциям с " + categoryName, resultRow.getExpenditureAmount(), StyleSaver.getStyle(wb, StyleImp.RESULT));
            createResult(wb, sheet, resultRow.getRow() + 2, 0, "Итого прибыль/убыток по операциям с " + categoryName, resultRow.getRevenueAmount() - resultRow.getExpenditureAmount(), StyleSaver.getStyle(wb, StyleImp.RESULT));
            resultRowTotal.setRevenueAmount(resultRowTotal.getRevenueAmount() + resultRow.getRevenueAmount());
            resultRowTotal.setExpenditureAmount(resultRowTotal.getExpenditureAmount() + resultRow.getExpenditureAmount());
            rowNum.set(resultRow.getRow() + 4);
        });

        resultRowTotal.setRow(rowNum.get());
        return resultRowTotal;
    }


    private ExpenditureModel getExpenditureModel(Movement movement, OperationType operationType) {
        return getExpenditureModel(movement, operationType, 1d);
    }

    private ExpenditureModel getExpenditureModel(Movement movement, OperationType operationType, Double ratio) {
        ExpenditureModel expenditureModel = null;
        if (operationType.equals(OperationType.BUY_LONG) || operationType.equals(OperationType.BUY_SHORT) ) {
            expenditureModel = new ExpenditureModel(operationType, movement.getTimestamp(), movement.getPrice(), movement.getQuantity(), movement.getCurrencyName(), Integer.toString(AssetType.getAssert(movement.getType()).getBuy()), operationType.getText(), movement.getAmountInCur());
        } else if (operationType.equals(OperationType.COMMISSION_SALE)) {
            if (movement.getCommission() != null) {
                expenditureModel = new ExpenditureModel(operationType, movement.getTimestamp(), movement.getQuantity(), movement.getCurrencyName(), Integer.toString(AssetType.getAssert(movement.getType()).getCommissionSale()), operationType.getText(), movement.getCommission() < 0 ? movement.getCommission() * ratio : -1 * movement.getCommission() * ratio);
            }
        } else if (operationType.equals(OperationType.COMMISSION_BUY)) {
            if (movement.getCommission() != null) {
                expenditureModel = new ExpenditureModel(operationType, movement.getTimestamp(), movement.getQuantity(), movement.getCurrencyName(), Integer.toString(AssetType.getAssert(movement.getType()).getCommissionBuy()), operationType.getText(), movement.getCommission() * ratio);
            }

        } else if (operationType.equals(OperationType.COUPON_NKD_MINUS)) {
            expenditureModel = new ExpenditureModel(operationType, movement.getTimestamp(), movement.getPrice(), movement.getQuantity(), movement.getCurrencyName(), Integer.toString(AssetType.getAssert(movement.getType()).getBuy()), operationType.getText(), movement.getAmountInCur() != null ? -1 * movement.getAmountInCur() : null);
        } else if (operationType.equals(OperationType.COUPON_NKD)) {
            expenditureModel = new ExpenditureModel(operationType, movement.getTimestamp(), movement.getPrice(), movement.getQuantity(), movement.getCurrencyName(), Integer.toString(AssetType.getAssert(movement.getType()).getBuy()), operationType.getText(), movement.getAmountInCur());
        } else if (operationType.equals(OperationType.BOND_CLOSED_LOT)) {
            expenditureModel = new ExpenditureModel(operationType, movement.getTimestamp(), movement.getPrice(), movement.getQuantity(), movement.getCurrencyName(), Integer.toString(AssetType.getAssert(movement.getType()).getBuy()), operationType.getText(), movement.getAmountInCur());
        } else {

            log.warn("Нет обработчика {}", operationType);
//            throw new RuntimeException(operationType.toString());

        }
        return expenditureModel;
    }

    private RevenueModel getRevenueModel(Revenue revenue, OperationType operationType) {
        RevenueModel revenueModel = new RevenueModel(operationType, revenue.getTimestamp(), revenue.getPrice(), revenue.getQuantity(), revenue.getCurrencyName(), Integer.toString(AssetType.getAssert(revenue.getType()).getRevenueCode()), operationType.getText(), revenue.getAmountInCur());
        valuteService.updateCurrObject(revenueModel);
        return revenueModel;
    }

    private static void dump(Workbook wb, Sheet sheet, ResultRow resultRow, List<Deal> dealList) {

        for (Deal deal : dealList) {
            ResultRow resultRowDeal = new ResultRow(resultRow.getRow());
            dump(wb, sheet, resultRowDeal, deal);
//            createResult(wb, sheet, resultRowDeal.getRow(), 0, "Итого доход по операции "  , resultRowDeal.getRevenueAmount(), IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.REVENUE_RESULT), IncomeService.getFont(wb, true, (short) 9)));
//            createResult(wb, sheet, resultRowDeal.getRow(), 9, "Итого расход по операции", resultRowDeal.getExpenditureAmount(), IncomeService.getCellStyleColor(wb, ExcelHelper.getColor(ColorImp.EXPENDITURE_RESULT), IncomeService.getFont(wb, true, (short) 9)));
//            resultRowDeal.setRow(resultRowDeal.getRow() + 2);
            if (!deal.getRevenueList().isEmpty()) {
                createResult(wb, sheet, resultRowDeal.getRow(), 0, "Итого прибыль/убыток по позиции " + deal.getCompanyCode(), resultRowDeal.getRevenueAmount() - resultRowDeal.getExpenditureAmount(), StyleSaver.getStyle(wb, StyleImp.RESULT));
                resultRow.setRow(resultRowDeal.getRow() + 2);
            }
            resultRow.setRevenueAmount(resultRow.getRevenueAmount() + resultRowDeal.getRevenueAmount());
            resultRow.setExpenditureAmount(resultRow.getExpenditureAmount() + resultRowDeal.getExpenditureAmount());

        }
//        resultRow.setRow(resultRow.getRow() + 2);

    }

    private static void dump(Workbook wb, Sheet sheet, ResultRow resultRow, Deal deal) {
        /// Если нет прибыли, то и шапка не нужна, а раздел есть так как может быть расход без дохода
        /// расход без дохода отобразится в общих расходах
        if (deal.getRevenueList().isEmpty()) {
            return;
        }
        AtomicInteger rowNum = new AtomicInteger(resultRow.getRow());
        Row row = sheet.createRow(rowNum.get());
        Cell cell = row.createCell(0);
        cell.setCellValue(deal.getCompanyCode());
        cell.setCellStyle(StyleSaver.getStyle(wb, StyleImp.TABLE_HEAD));
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 17));


        row = sheet.createRow(rowNum.incrementAndGet());
        cell = row.createCell(0);
        cell.setCellValue("Доход");
        cell.setCellStyle(StyleSaver.getStyle(wb, StyleImp.REVENUE));
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 0, 8));

//        row = sheet.createRow(rowNum);
        cell = row.createCell(9);
        cell.setCellValue("Расход");
        cell.setCellStyle(StyleSaver.getStyle(wb, StyleImp.EXPENDITURE));
        sheet.addMergedRegion(new CellRangeAddress(rowNum.get(), rowNum.get(), 9, 17));

        deal.getRevenueList().forEach(revenueModel -> dump(wb, sheet, resultRow, revenueModel, revenueModel.getExpenditureModelList(), rowNum));
// Выгрузка без пары
        //        dump(wb, sheet, resultRow, null, deal.getExpenditureModelNotRevenueList(), rowNum);

        resultRow.setRow(rowNum.incrementAndGet());
    }

    private static void dump(Workbook wb, Sheet sheet, ResultRow resultRow, RevenueModel revenueModel, List<ExpenditureModel> expenditureModelList, AtomicInteger rowNum) {
        IncomeService.createHead(sheet, rowNum.incrementAndGet(), 0, new String[]{"Дата", "Цена", "Кол-во", "В валюте", "Валюта", "Курс", "В рублях", "Код", "Вид дохода"}, StyleSaver.getStyle(wb, StyleImp.COLUMN_HEAD_REVENUE));

        IncomeService.createHead(sheet, rowNum.get(), 9, new String[]{"Дата", "Цена", "Кол-во", "В валюте", "Валюта", "Курс", "В рублях", "Код", "Вид расхода"}, StyleSaver.getStyle(wb, StyleImp.COLUMN_HEAD_EXPENDITURE));

        int colRow = Math.max(1, expenditureModelList.size());
        rowNum.incrementAndGet();
        double amountRevenue = 0.0;
        double amountExpenditure;
        if (revenueModel != null) {
            amountRevenue = createRows(wb, sheet, rowNum.get(), 0, revenueModel);
            FinanceResultService.addCode(revenueModel.getCode(), revenueModel.getAmount());
        }

        amountExpenditure = createRows(wb, sheet, rowNum.get(), 9, expenditureModelList, revenueModel != null ? revenueModel.getCode() : "1530");

        rowNum.set(rowNum.get() + colRow);

        createResult(wb, sheet, rowNum.get(), 0, "Итого доход по операции", amountRevenue, StyleSaver.getStyle(wb, StyleImp.REVENUE_RESULT));
        createResult(wb, sheet, rowNum.getAndIncrement(), 9, "Итого расход по операции", amountExpenditure, StyleSaver.getStyle(wb, StyleImp.EXPENDITURE_RESULT));

        createResult(wb, sheet, rowNum.getAndIncrement(), 0, "Итого прибыль/убыток по позиции", amountRevenue - amountExpenditure, StyleSaver.getStyle(wb, StyleImp.TABLE_RESULT));

        resultRow.setRevenueAmount(resultRow.getRevenueAmount() + amountRevenue);
        resultRow.setExpenditureAmount(resultRow.getExpenditureAmount() + amountExpenditure);
    }

    private static Double createRows(Workbook wb, Sheet sheet, Integer rowNum, int cellStart, MovementModel movementModel) {
        int cellStartRow = cellStart;
        Row row = sheet.getRow(rowNum);
        if (row == null) {
            row = sheet.createRow(rowNum);
        }
        CellStyle cellStyle = IncomeService.getFontStyle(wb, (short) 9);
        IncomeService.addCell(wb, row, cellStartRow, movementModel.getTimestamp());
        cellStartRow++;

        IncomeService.addCell(wb, row, cellStartRow, movementModel.getPrice(), cellStyle);
        cellStartRow++;

        IncomeService.addCell(wb, row, cellStartRow, movementModel.getQuantity(), cellStyle);
        cellStartRow++;

        IncomeService.addCell(wb, row, cellStartRow, movementModel.getAmountInCur(), cellStyle);
        cellStartRow++;

        IncomeService.addCell(row, cellStartRow, movementModel.getCurrencyCode() == null ? null : movementModel.getCurrencyCode() + "/" + movementModel.getCurrencyName(), cellStyle);
        cellStartRow++;

        IncomeService.addCell(wb, row, cellStartRow, movementModel.getCourse(), cellStyle);
        cellStartRow++;

        IncomeService.addCell(wb, row, cellStartRow, movementModel.getAmount(), cellStyle);
        cellStartRow++;
        IncomeService.addCell(row, cellStartRow, movementModel.getCode(), IncomeService.getCellStyleColor(wb, IncomeService.getFont(wb, (short) 9), true));
        cellStartRow++;

        IncomeService.addCell(row, cellStartRow, movementModel.getTypeOf(), IncomeService.getCellStyleColor(wb, IncomeService.getFont(wb, (short) 9), true));
        return movementModel.getAmount();
    }

    private static Double createRows(Workbook wb, Sheet sheet, Integer rowNum, int cellStart, List<? extends MovementModel> movementList, String codeRev) {

        double amountAll = 0f;
        for (MovementModel movementModel : movementList) {

            amountAll = amountAll + createRows(wb, sheet, rowNum++, cellStart, movementModel);

        }
        FinanceResultService.addCode(codeRev, -1 * amountAll);
        return amountAll;

    }

    private static void createResult(Workbook wb, Sheet sheet, Integer rowNum, Integer cellStart, String text, double amount, CellStyle style) {
        Row row = sheet.getRow(rowNum);
        if (row == null)
            row = sheet.createRow(rowNum);
        IncomeService.addCell(row, cellStart, text, style);
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, cellStart, cellStart + 6));
        IncomeService.addCell(wb, row, cellStart + 7, amount, style);
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, cellStart + 7, cellStart + 7 + 1));

    }

    @Autowired
    public void setRevenueService(RevenueService revenueService) {
        this.revenueService = revenueService;
    }

    @Autowired
    public void setExpenditureService(ExpenditureService expenditureService) {
        this.expenditureService = expenditureService;
    }

    @Autowired
    public void setValuteService(ValuteService valuteService) {
        this.valuteService = valuteService;
    }

    @Autowired
    public void setBondService(BondService bondService) {
        this.bondService = bondService;
    }

}
