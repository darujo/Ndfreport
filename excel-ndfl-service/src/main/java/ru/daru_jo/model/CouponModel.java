package ru.daru_jo.model;

import lombok.Getter;
import lombok.Setter;
import ru.daru_jo.entity.Bond;
import ru.daru_jo.entity.Movement;
import ru.daru_jo.type.AssetType;
import ru.daru_jo.type.DealType;

import java.sql.Timestamp;
@Getter
public class CouponModel implements CurrencyModel, Movement {
    private final String code;
    private final Timestamp timestamp;
    private final Double amountInCur;
    private final String currencyName;
    @Setter
    private String currencyCode;
    @Setter
    private Double course;
    @Setter
    private Double amount;

    public CouponModel(Bond coupon){
        this(coupon.getCode(),coupon.getDate(),coupon.getAmount(),coupon.getCurrency());
    }

    public CouponModel(String code, Timestamp timestamp, Double amountInCur, String currencyName) {
        this.code = code;
        this.timestamp = timestamp;
        this.amountInCur = amountInCur;
        this.currencyName = currencyName;
    }


    @Override
    public String getCategory() {
        return DealType.FOND.toString();
    }

    @Override
    public String getType() {
        return AssetType.Bonds.toString();
    }

    @Override
    public String getCompanyName() {
        return "Тикеры купонов";
    }

    @Override
    public Double getPrice() {
        return amountInCur;
    }

    @Override
    public Double getQuantity() {
        return 1.0;
    }

    @Override
    public Double getCommission() {
        return null;
    }
}
