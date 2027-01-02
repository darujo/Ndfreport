package ru.daru_jo.service;

import com.opencsv.CSVReader;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.daru_jo.entity.*;
import ru.daru_jo.service.db.*;
import ru.daru_jo.service.pars.Fees;
import ru.daru_jo.type.AssetType;
import ru.daru_jo.type.OperationType;

import java.io.Reader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
public class ParserCSVService {
    private RevenueService revenueService;
    private ExpenditureService expenditureService;
    private BondService bondService;
    private DividendService dividendService;
    private DividendTaxService dividendTaxService;
    private PercentService percentService;
    private ExpensesService expensesService;
    private OrderAccountService orderAccountService;
    private final ThreadLocal<String> delimDouble = new ThreadLocal<>();
    ThreadLocal<Boolean> loadDividend = new ThreadLocal<>();


    @Transactional
    public int readDataLineByLine(OrderAccount orderAccount, Reader reader, String delimDouble) {
        loadDividend.set(false);
        orderAccount.setError(null);
        this.delimDouble.set(delimDouble);
        Map<String, Map<LocalDate, Fees>> mapFees = new HashMap<>();
        int count = 0;
        try {
            CSVReader csvReader = new CSVReader(reader);
            String[] nextRecord;
            AtomicReference<Long> revenueId = new AtomicReference<>(null);

            // we are going to read data line by line
            while ((nextRecord = csvReader.readNext()) != null) {
                try {
                    count = count + parserLine(orderAccount, nextRecord, mapFees,revenueId);
                } catch (Exception e) {
                    orderAccount.setError(e.getMessage());
                    orderAccountService.save(orderAccount);
                    log.error(Arrays.toString(nextRecord));
                    log.error(e.getMessage(), e);
                }
            }
            if(orderAccount.getError() == null) {
                orderAccountService.save(orderAccount);
            }


        } catch (Exception e) {
            orderAccount.setError(e.getMessage());
            log.error(e.getMessage(), e);
            orderAccountService.save(orderAccount);
        }
        mapFees
                .values()
                .forEach(timestampFeesMap ->
                        timestampFeesMap
                                .values()
                                .forEach(fees -> saveFees(orderAccount, fees)));

        return count;
    }


    private int parserLine(OrderAccount orderAccount, String[] nextRecord, Map<String, Map<LocalDate, Fees>> mapFees,AtomicReference<Long> revenueId) {

        if (nextRecord.length > 3) {
            if (nextRecord[0].equals("Сделки") || nextRecord[0].equals("Trades")) {
                if (nextRecord[2].equals("Order")) {
                    return saveRevenue(orderAccount, nextRecord, revenueId);
                } else if (nextRecord[2].equals("ClosedLot")) {
                    return saveExpenditure(orderAccount, nextRecord, revenueId);

                }
            } else if (nextRecord[0].equals("Statement")
                    && nextRecord[1].equals("Data")
                    && nextRecord[2].equals("Period")
            ) {
                String[] period = nextRecord[3].split(" ");
                if (period.length > 3) {
                    orderAccount.setYear(period[2]);
                    orderAccountService.save(orderAccount);

                }
            } else if (nextRecord[0].equals("Информация о счете") || nextRecord[0].equals("Account Information")) {
                if (nextRecord[1].equals("Data")
                        && (nextRecord[2].equals("Account")
                        || nextRecord[2].equals("Счет"))) {
                    orderAccount.setAccount(nextRecord[3]);
                    orderAccountService.save(orderAccount);
                }
            } else if (nextRecord[0].equals("Проценты по облигациям: получено") || nextRecord[0].equals("Bond Interest Received")) {
                if (checkOperationType(OperationType.COUPON_PAYMENT, nextRecord, 4)) {
                    return saveCoupon(orderAccount, nextRecord);
                }

                if (checkOperationType(OperationType.COUPON_NKD, nextRecord, 4)) {
                    return saveNKDCoupon(orderAccount, nextRecord, OperationType.COUPON_NKD);
                }


            } else if (nextRecord[0].equals("Выплаченные проценты по облигациям") || nextRecord[0].equals("Bond Interest Paid")) {
                if (checkOperationType(OperationType.COUPON_NKD_MINUS, nextRecord, 4)) {
                    return saveNKDCoupon(orderAccount, nextRecord, OperationType.COUPON_NKD_MINUS);
                }
            } else if (nextRecord[0].equals("Dividends")) {
                if (nextRecord[1].equals("Header")
                        && nextRecord[2].equals("Currency")
                        && nextRecord[3].equals("Date")
                        && nextRecord[4].equals("Description")
                        && nextRecord[5].equals("Amount")
                ) {
                    loadDividend.set(nextRecord.length < 7 || !nextRecord[6].equals("Code"));
                } else if (loadDividend.get() && !nextRecord[4].isBlank()) {
                    return saveDividend(orderAccount, nextRecord);
                }

            } else if (nextRecord[0].equals("Withholding Tax")) {
                if (!nextRecord[4].isBlank() && !nextRecord[4].equals("Description")) {
                    return saveDividendTax(orderAccount, nextRecord);
                }
            } else if (nextRecord[0].equals("Corporate Actions")) {
                return saveCorporateAction(orderAccount, nextRecord);
            } else if (nextRecord[0].equals("Interest")) {
                return saveInterest(orderAccount, nextRecord);
            } else if (nextRecord[0].equals("Fees")) {
                return saveFees(nextRecord, mapFees);
            } else if (nextRecord[0].equals("Broker Interest Paid")) {
                return saveBrokerInterestPaid(orderAccount, nextRecord);
            } else if (nextRecord[0].equals("Transaction Fees")) {
                return saveTransactionFees(orderAccount, nextRecord);
            } else if (nextRecord[0].equals("CYEP/Broker Fees")) {
                return saveCYEP(orderAccount, nextRecord);
            }
        }
        return 0;
    }

    /**
     * 0               ,1     ,2             ,3       ,4                     ,5     ,6           ,7       ,8          ,9       ,10
     * Transaction Fees,Header,Asset Category,Currency,Date/Time             ,Symbol,Description ,Quantity,Trade Price,Amount  ,Code
     * Transaction Fees,Data  ,Stocks        ,GBP     ,"2022-01-25, 06:45:25",EVR   ,EVRAZ PLC   ,303     ,4.938      ,-7.48105,
     * Transaction Fees,Data  ,              ,        ,                      ,      ,UK Stamp Tax,        ,           ,-7.48105,
     */

    private int saveTransactionFees(OrderAccount orderAccount, String[] record) {
        if (record[2].equals("Stocks")) {
            Expenses expenses = new Expenses(
                    record[6],
                    getLDForDateTime(record[4]),
                    parsDouble(record[9]),
                    record[3],
                    orderAccount,
                    OperationType.EXPENSES_TRANSACTION_FEES.toString());
            expensesService.save(expenses);
            printRecord(record);
            return 0;
        }
        return 0;
    }

    /**
     * 0               ,1     ,2           ,3         ,4                           ,5        ,6
     * CYEP/Broker Fees,Header,Currency    ,Date      ,Description                 ,Amount   ,Code
     * CYEP/Broker Fees,Data  ,EUR         ,2024-01-04,EUR CYEP Income for Dec-2023,4.36     ,
     * CYEP/Broker Fees,Data  ,Total       ,          ,                            ,51.25    ,
     * CYEP/Broker Fees,Data  ,Total in USD,          ,                            ,55.556553,
     * CYEP/Broker Fees,Notes ,Irish tax rules will apply to CYEP payments paid to you by Interactive Brokers Ireland Limited ("IBIE") following the merger between IBIE and Interactive Brokers Central Europe Zrt. ("IBCE"). IBIE may be required to withhold tax on such payments. For the avoidance of doubt, these rules apply to all CYEP payments paid by IBIE, including those paid in respect of income accrued at IBCE prior to the date the merger takes effect. For more info on the merger, please visit
     *
     */

    private int saveCYEP(OrderAccount orderAccount, String[] record) {
        if (record[1].equals("Data") &&
                !record[2].startsWith("Total")
        ) {
            Percent percent = new Percent(
                    null,
                    record[4],
                    getLDForDate(record[3]),
                    parsDouble(record[5]),
                    record[2],
                    orderAccount,
                    OperationType.INTEREST_CYEP_FEES.toString());
            percentService.save(percent);
            printRecord(record);
            return 1;
        }
        return 0;
    }


    /**
     * 0                   ,1     ,2       ,3         ,4                              ,5     ,6
     * Broker Interest Paid,Header,Currency,Date      ,Description                    ,Amount,Code,,,,,,,,,,,
     * Broker Interest Paid,Data  ,EUR     ,2022-01-05,EUR Debit Interest for Dec-2021,-34.76,,,,,,,,,,,,
     */

    private int saveBrokerInterestPaid(OrderAccount orderAccount, String[] record) {
        if (!record[2].startsWith("Total")
                && !record[1].equals("Header")) {
            Expenses expenses = new Expenses(
                    record[4],
                    getLDForDate(record[3]),
                    parsDouble(record[5]),
                    record[2],
                    orderAccount,
                    OperationType.EXPENSES_INTEREST_PAID.toString());
            expensesService.save(expenses);
            printRecord(record);
            return 0;
        }
        return 0;
    }

    /**
     * 0   ,1     ,2         ,3       ,4         ,5                                     ,6
     * Fees,Header,Subtitle  ,Currency,Date      ,Description                           ,Amount
     * Fees,Data  ,Other Fees,USD     ,2022-01-04,K******2K:Global Snapshot for Dec 2021,-0.03
     * Fees,Data  ,Other Fees,USD     ,2022-01-04,K******2K:Global Snapshot for Dec 2021,0.03
     */
    private int saveFees(String[] record, Map<String, Map<LocalDate, Fees>> mapFees) {
        if (!record[6].equals("Amount")
                && !record[2].startsWith("Total")
                && !record[1].startsWith("Notes")) {

            double amount = parsDouble(record[6]);
            if (addFees(mapFees, record[5], getLDForDate(record[4]), amount, record[3])) {
                printRecord(record);
            } else {
                printRecordError(record);
            }
            return 0;
        }
        return 0;
    }

    private boolean addFees(Map<String, Map<LocalDate, Fees>> mapFees, String code, LocalDate date, double amount, String currency) {
        String codeSave = code.replace("Cancel[", "").replace("]", "").toLowerCase();
        Map<LocalDate, Fees> dateFeesMap = mapFees.computeIfAbsent(codeSave, s -> new HashMap<>());

        if (code.startsWith("Cancel")) {
            boolean flag = false;
            for (Fees feesSave : dateFeesMap.values()) {
                for (Double amountSave : feesSave.getDoubleList()) {
                    if (amountSave.equals(-1 * amount)) {
                        feesSave.addAmount(amount);
                        flag = true;
                        break;
                    }
                }
                if (flag) {
                    break;
                }
            }
            if (!flag) {
                Fees fees = new Fees(code, date, amount, currency);
                dateFeesMap.put(date, fees);
            }
            return flag;
        }
        Fees fees = dateFeesMap.get(date);
        if (fees == null) {
            fees = new Fees(code, date, amount, currency);
            dateFeesMap.put(date, fees);
        } else {
            fees.addAmount(amount);
        }
        return true;

    }

    private void saveFees(OrderAccount orderAccount, Fees fees) {
        double amount = fees.getAmount();
        if (amount > 0) {
            Percent percent = new Percent(
                    null,
                    fees.getCode(),
                    fees.getDate(),
                    amount,
                    fees.getCurrency(),
                    orderAccount,
                    OperationType.INTEREST_FEES.toString());
            percentService.save(percent);
        } else if (amount < 0) {
            Expenses expenses = new Expenses(
                    fees.getCode(),
                    fees.getDate(),
                    amount,
                    fees.getCurrency(),
                    orderAccount,
                    OperationType.EXPENSES_FEES.toString());
            expensesService.save(expenses);
        }


    }

    /**
     * 0       ,1     ,2       ,3         ,4                              ,5
     * Interest,Header,Currency,Date      ,Description                    ,Amount
     * Interest,Data  ,EUR     ,2022-01-05,EUR Debit Interest for Dec-2021,-34.76
     */

    private int saveInterest(OrderAccount orderAccount, String[] record) {
        if (!record[2].startsWith("Total")
                && !record[1].startsWith("Header")
                && !record[4].startsWith("Purchase Accrued Interest ")
                && !record[4].startsWith("Bond Coupon Payment ")
                && !record[4].startsWith("Sold Accrued Interest ")
        ) {
            Percent percent = new Percent(
                    null,
                    record[4],
                    getLDForDate(record[3]),
                    parsDouble(record[5]),
                    record[2],
                    orderAccount,
                    OperationType.INTEREST.toString());
            percentService.save(percent);
            printRecord(record);
            return 1;
        }
        return 0;
    }

    /**
     * 0                ,1     ,2             ,3       ,4          ,5                     ,6                                                                                                                              ,7       ,8       ,9    ,10          ,11
     * Corporate Actions,Header,Asset Category,Currency,Report Date,Date/Time             ,Description                                                                                                                    ,Quantity,Proceeds,Value,Realized P/L,Code
     * Corporate Actions,Data  ,Bonds         ,USD     ,2025-01-02 ,"2025-01-01, 20:25:00","(US81180WAL54) Full Call / Early Redemption for USD 1.00 per Bond (STX 4 3/4 01/01/25 WAL5, STX 4 3/4 01/01/25, US81180WAL54)",-12000  ,12000   ,0    ,-46.66      ,
     * Corporate Actions,Data  ,Bonds         ,USD     ,Closed Lot:,2022-03-14            ,Basis: 2044.56                                                                                                                 ,2000    ,        ,     ,-44.56      ,LT
     */

    private final ThreadLocal<String> bondCode = new ThreadLocal<>();

    private int saveCorporateAction(OrderAccount orderAccount, String[] record) {
        if (record[2].equals("Bonds")) {
            if (record[6].contains("Full Call / Early Redemption")) {
                return saveBondFullCall(orderAccount, record);
            } else if (record[4].equals("Closed Lot:")) {
                return saveBondClosedLot(orderAccount, bondCode.get(), record);
            } else {
                bondCode.remove();
            }
        }
        return 0;
    }

    private int saveBondClosedLot(OrderAccount orderAccount, String bondCode, String[] record) {
        Bond bond = new Bond(
                null,
                bondCode,
                getLDForDate(record[5]),
                parsDouble(record[7]),
                record[3],
                orderAccount,
                OperationType.BOND_CLOSED_LOT.toString(),
                parsDouble(record[7])
        );
        bondService.save(bond);
        printRecord(record);
        return 0;
    }

    private int saveBondFullCall(OrderAccount orderAccount, String[] record) {
        String code = getCodeBondFull(record[6]);
        Bond bond = new Bond(
                null,
                code,
                getLDForDateTime(record[5]),
                record[3],
                orderAccount,
                OperationType.BOND_FULL_CALL.toString(),
                parsDouble(record[7])
        );
        bondService.save(bond);
        printRecord(record);
        bondCode.set(code);
        return 0;
    }

    /**
     * @param orderAccount заказ
     * @param record       массив
     *                     Dividends,Header,Currency,Date,Description,Amount
     *                     0        ,1     ,2       ,3   ,4          ,5
     */
    private int saveDividend(OrderAccount orderAccount, String[] record) {
        Dividend dividend = new Dividend(
                null,
                getCodeDividend(record[4]),
                getLDForDate(record[3]),
                parsDouble(record[5]),
                record[2],
                getCountryDividend(record[4]),
                orderAccount);
        dividendService.save(dividend);
        printRecord(record);
        return 1;
    }

    /**
     * @param orderAccount заказ
     * @param record       массив
     *                     Withholding Tax,Header,Currency,Date      ,Description                                                 ,Amount,Code
     *                     0              ,1     ,2       ,3         ,4                                                           ,5     ,6
     *                     Withholding Tax,Data  ,USD     ,2025-03-17,GOOG(US02079K1079) Cash Dividend USD 0.20 per Share - US Tax,-36.09,
     *                     Withholding Tax,Data  ,EUR     ,2024-08-05,Withholding @ 20% on CYEP Income for Jul-2024               ,-3.1  ,
     */
    private int saveDividendTax(OrderAccount orderAccount, String[] record) {
        LocalDate localDate = getLDForDate(record[3]);
        if (LocalDate.of(Integer.parseInt(orderAccount.getYear()), 1, 1).isAfter(localDate)
                || LocalDate.of(Integer.parseInt(orderAccount.getYear()), 12, 31).isBefore(localDate)) {
            return 0;
        }
        DividendTax dividendTax = new DividendTax(
                null,
                getCodeDividendTax(record[4]),
                getLDForDate(record[3]),
                parsDouble(record[5]),
                record[2],
                orderAccount);
        dividendTaxService.save(dividendTax);
        printRecord(record);
        return 1;
    }

    private String getCodeDividend(String s) {
        try {


            return s.substring( /*s.indexOf("(") + 1*/ 0, s.indexOf(")") + 1);
        } catch (StringIndexOutOfBoundsException e) {
            log.error(s, e);
            throw e;
        }
    }

    private String getCodeDividendTax(String s) {
        try {


            return s.substring( /*s.indexOf("(") + 1*/ 0, s.indexOf(")") + 1);
        } catch (StringIndexOutOfBoundsException e) {
            return s;
        }
    }

    private String getCountryDividend(String s) {
        return s.substring(s.indexOf("(") + 1).substring(0, 2);
    }

    /**
     * @param orderAccount заказ
     * @param record       массив
     *                     Bond Interest Received          ,Header,Currency,Date,Description,Amount,Code
     *                     Проценты по облигациям: получено,Header,Валюта  ,Дата,Описание   ,Сумма ,Код
     *                     0                               ,1     ,2       ,3   ,4          ,5     ,6
     */

    private int saveCoupon(OrderAccount orderAccount, String[] record) {
        String code = getCodeCoupon(record[4]);
        code = getCodeBeforeDate(code);
        Bond coupon = new Bond
                (null,
                        code,
                        getLDForDate(record[3]),
                        parsDouble(record[5]),
                        record[2],
                        orderAccount,
                        OperationType.COUPON_PAYMENT.toString());

        bondService.save(coupon);
        printRecord(record);
        return 1;
    }

    private int saveNKDCoupon(OrderAccount orderAccount, String[] record, OperationType operationType) {
        Bond bond = new Bond
                (null,
                        record[4],
                        getLDForDate(record[3]),
                        parsDouble(record[5]),
                        record[2],
                        orderAccount,
                        operationType.toString());

        bondService.save(bond);
        printRecord(record);
        return 0;
    }

//    private void saveNKDCoupon(OrderAccount orderAccount, String[] record, OperationType operationType) {
//        Bond coupon = new Bond
//                (null,
//                        record[4],
//                        getDateForDate(record[3]),
//                        parsDouble(record[5]),
//                        record[2],
//                        orderAccount,
//                        operationType.toString());
//
//        bondService.save(coupon);
//        printRecord(record);
//    }

    private String getCodeCoupon(String s) {
        return s.substring(s.indexOf("(") + 1, s.indexOf("-"));
    }

    private String getCodeBondFull(String s) {
        return s.substring(s.indexOf("(") + 1, s.indexOf(")"));
    }

    /**
     *
     * @param orderAccount Заказ
     * @param record       Массив:
     *                     Trades  ,Header,DataDiscriminator,Asset Category,Currency,Symbol,Date/Time             ,Exchange,Quantity,T. Price,C. Price,Proceeds  ,Comm/Fee      ,Basis         ,Realized P/L,MTM P/L,Code,
     *                            0,     1,                2,             3,       4,     5,                     6,       7,       8,       9,      10,        11,            12,            13,          14,     15,  16,  17
     *                     long
     *                     Trades  ,Data  ,            Order,        Stocks,      USD,  AAPL,"2024-06-06, 11:20:00",-      ,      -2, "195,65","194,48","391,3"  ,"-0,35766739" ,"-380,926457" , "10,015876", "2,34",   C,
     *                     short
     *                     Trades  ,Data  ,Order            ,Stocks        ,USD     ,AAPL  ,"2024-05-24, 14:46:55",-       ,       2, "190,29","189,98","-380,58","-0,34645725" ,"380,92645725",           0,"-0,62",   O,
     */
    private int saveRevenue(OrderAccount orderAccount, String[] record, AtomicReference<Long> revenueId) {
        if(Arrays.asList(record[16].split(";")).contains("O")){
            return 0;
        }
        try {
            AssetType assetType = AssetType.getAssert(record[3]);
            Revenue revenue;
            int bonds = assetType.getAssetCategory().equals("Bonds") ? 100 : 1;
            if (record[8].startsWith("-")) {

                revenue = new Revenue(null,
                        assetType.getType().toString(),
                        record[3],
                        record[4],
                        getCodeBeforeDate(record[5]),
                        getLDForDateTime(record[6]),
                    -1 * parsDouble(record[8]),
                        parsDouble(record[9]) / bonds,
                        parsDouble(record[11]),
                        parsDouble(record[12]),
                        orderAccount,
                        OperationType.SALE_LONG.toString());
            } else {
                revenue = new Revenue(null,
                        assetType.getType().toString(),
                        record[3],
                        record[4],
                        getCodeBeforeDate(record[5]),
                        getLDForDateTime(record[6]),
                        parsDouble(record[8]),
                        parsDouble(record[9]) / bonds,
                        -1 * parsDouble(record[11]),
                        parsDouble(record[12]),
                        orderAccount,
                        OperationType.SALE_SHORT.toString());
            }
            revenue = revenueService.save(revenue);
            revenueId.set(revenue.getId());
            printRecord(record);
            return 1;
        } catch (NumberFormatException e) {
            printRecordError(record);
            System.out.println();
            log.error(e.getMessage(), e);

        }
        return 0;
    }

    /**
     *
     * @param orderAccount Заказ
     * @param record       Массив:
     *                     Trades,Header,DataDiscriminator,Asset Category,Currency,            Symbol, Date/Time,Exchange,Quantity,         T. Price,C. Price,Proceeds,Comm/Fee,        Basis, Realized P/L,MTM P/L,Code,
     *                          0,     1,                2,             3,       4,                 5,         6,       7,       8,                9,      10,      11,      12,           13,           14,     15,  16
     *                     long
     *                     Trades,  Data,        ClosedLot,         Bonds,     USD,CXW 8 1/4 04/15/26,2023-02-07,        ,    5000,          1.03414,        ,        ,        ,       5170.7,        39.25,       ,LT
     *                     short
     *                     Trades,  Data,        ClosedLot,        Stocks,     USD,                BA,2023-12-20,        ,    -100,     265.78392866,        ,        ,        ,-26578.392866,  3578.392866,       ,ST
     *
     */
    private int saveExpenditure(OrderAccount orderAccount, String[] record, AtomicReference<Long> revenueId) {
        try {
            Expenditure expenditure;
            if (!record[8].startsWith("-")) {
                expenditure = new Expenditure(null,
                        AssetType.getAssert(record[3]).getType().toString(),
                        record[3],
                        record[4],
                        record[5],
                        getLDForDate(record[6]),
                        parsDouble(record[8]),
                        parsDouble(record[9]),
                        parsDouble(record[13]),
                        record[12].isBlank() ? null : parsDouble(record[12]),
                        orderAccount,
                        OperationType.BUY_LONG.toString(),
                        revenueId.get());
            } else {
                expenditure = new Expenditure(null,
                        AssetType.getAssert(record[3]).getType().toString(),
                        record[3],
                        record[4],
                        record[5],
                        getLDForDate(record[6]),
                        -1 * parsDouble(record[8]),
                        parsDouble(record[9]),
                        -1 * parsDouble(record[13]),
                        record[12].isBlank() ? null : parsDouble(record[12]),
                        orderAccount,
                        OperationType.BUY_SHORT.toString(),
                        revenueId.get());
            }
            expenditureService.save(expenditure);
            printRecord(record);
            return 0;
        } catch (Exception e) {
            printRecordError(record);
            System.out.println();
            log.error(e.getMessage(), e);

        }
        return 0;
    }

    private static void printRecordError(String[] record) {
        log.warn(Arrays.toString(record));

    }

    private static void printRecord(String[] record) {
        log.info(Arrays.toString(record));

    }

    private boolean checkOperationType(OperationType operationType, String[] record, int item) {
        if (operationType.getParsText() == null) {
            return false;
        }
        for (String start : operationType.getParsText()) {
            if (record[item].startsWith(start)) {
                record[item] = record[item].substring(start.length());
                return true;
            }
        }
        return false;
//        return operationType.getParsText().stream().anyMatch(text1 ->{ text ="dd",text::startsWith});
    }

    private LocalDate getLDForDateTime(String s) {
        return LocalDate.parse(s.substring(0, 10) );
    }

    private LocalDate getLDForDate(String s) {
        return LocalDate.parse(s);
    }

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yy");

    private String getCodeBeforeDate(String code) {
        String[] text = code.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String date : text) {
            if (sb.isEmpty()) {
                sb.append(date);
            } else {
                sb.append(" ").append(date);
            }
            if (isValidDate(date)) {
                break;
            }
        }
        return sb.toString();
    }

    // Для пользовательского формата
    public static boolean isValidDate(String text) {
        if (text == null) return false;

//        formatter.withResolverStyle(ResolverStyle.STRICT); // строгая проверка
        try {
            LocalDate.parse(text, formatter);

            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private Double parsDouble(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {


            if (delimDouble.get().equals(".")) {
                return Double.parseDouble(text.replace(",", ""));
            } else {
                return Double.parseDouble(text.replace(".", "").replace(delimDouble.get(), "."));
            }
        } catch (NumberFormatException ex) {
            log.warn(text);
            throw ex;
        }
    }

    @Autowired
    public void setOrderAccountService(OrderAccountService orderAccountService) {
        this.orderAccountService = orderAccountService;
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
    public void setBondService(BondService bondService) {
        this.bondService = bondService;
    }

    @Autowired
    public void setDividendService(DividendService dividendService) {
        this.dividendService = dividendService;
    }

    @Autowired
    public void setDividendTaxService(DividendTaxService dividendTaxService) {
        this.dividendTaxService = dividendTaxService;
    }

    @Autowired
    public void setPercentService(PercentService percentService) {
        this.percentService = percentService;
    }

    @Autowired
    public void setExpensesService(ExpensesService expensesService) {
        this.expensesService = expensesService;
    }

}
