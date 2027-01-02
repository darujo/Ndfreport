package ru.daru_jo.type;

import lombok.Getter;

import java.util.Locale;

@Getter
public enum AssetType {
    //Фондовый рынок: ценные бумаги, обращающиеся на рынке
    STOCKS(DealType.FOND,
            "Stocks",
            "Акции",
            1530,
            201,
            201,
            201,
            201),
    BONDS(DealType.FOND,
            "Bonds",
            "Облигации",
            1530,
            201,
            201,
            201,
            201),
    EXCHANGE_TRADED_FUNDS(DealType.FOND,
            "Exchange-Traded Funds",
            "Биржевые фонды",
            1530,
            201,
            201,
            201,
            201),
    MUTUAL_FUNDS(DealType.FOND,
            "Mutual Funds",
            "Паевые инвестиционные фонды",
            1530,
            201,
            201,
            201,
            201),
    //    Валюта, металлы, товары (Interactive Brokers + номер счета)
    FOREX(DealType.CURRENCY,
            "Forex",
            "Forex",
            1520,
            903,
            903,
            903,
            903),
    //Производные финансовые инструменты, обращающиеся на рынке (ПФИ на акции и индексы)
    EQUITY_AND_INDEX_OPTIONS(DealType.INDEX,
            "Equity and Index Options",
            "Опционы на акции и индексы",
            1532,
            206,
            206,
            206,
            206),
    //ПФИ, не обращающиеся на рынке
    WARRANTS(DealType.PIF_NO,
            "Warrants",
            "Варранты",
            1533,
            220,
            220,
            220,
            220),
    FUTURES(DealType.PIF,
            "Futures",
            "Фьючерсы",
            1535,
            207,
            207,
            207,
            207),
    OPTIONS_ON_FUTURES(DealType.PIF,
            "Options On Futures",
            "Опционы на фьючерсы",
            1532,
            206,
            206,
            206,
            206)
    ;
    private final DealType type;
    private final String assetCategory;
    private final String name;
    private final Integer revenueCode;
    private final Integer buy;
    private final Integer commissionBuy;
    private final Integer commissionSale;
    private final Integer generalExpenses;

    AssetType(DealType type, String assetCategory, String name, Integer revenueCode, Integer buy, Integer commissionBuy, Integer commissionSale, Integer generalExpenses) {
        this.type = type;
        this.assetCategory = assetCategory;
        this.name = name;
        this.revenueCode = revenueCode;
        this.buy = buy;
        this.commissionBuy = commissionBuy;
        this.commissionSale = commissionSale;
        this.generalExpenses = generalExpenses;
    }

    public static AssetType getAssert(String name){
        return AssetType.valueOf(name.replace(" ","_").replace("-","_").toUpperCase(Locale.ROOT));
    }

}
