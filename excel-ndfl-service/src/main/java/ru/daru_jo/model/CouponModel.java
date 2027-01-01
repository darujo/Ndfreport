package ru.daru_jo.model;

import lombok.Getter;
import lombok.Setter;
import ru.daru_jo.entity.Bond;
import ru.daru_jo.entity.Movement;
import ru.daru_jo.type.AssetType;
import ru.daru_jo.type.DealType;

import java.time.LocalDate;

@Getter
public class CouponModel implements CurrencyModel, Movement {
    private final String code;
    private final LocalDate timestamp;
    @Setter
    private Double amountInCur;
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

    public CouponModel(String code, LocalDate timestamp, Double amountInCur, String currencyName) {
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
        return AssetType.BONDS.toString();
    }

    @Override
    public String getCompanyName() {
        return code;
    }

    @Override
    public Double getPrice() {
        return null;
    }

    @Override
    public Double getQuantity() {
        return null;
    }

    @Override
    public Double getCommission() {
        return null;
    }
}
