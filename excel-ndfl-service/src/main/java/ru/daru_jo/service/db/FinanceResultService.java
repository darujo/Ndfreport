package ru.daru_jo.service.db;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
public class FinanceResultService {
    private final static ThreadLocal<Map<String, Double>> codePlus = new ThreadLocal<>();
    private final static ThreadLocal<Map<String, Double>> codeMinus = new ThreadLocal<>();

    public static void addCode(String code, double amount) {
        if(codePlus.get() == null){
            codePlus.set(new HashMap<>());
        }
        if(codeMinus.get() == null){
            codeMinus.set(new HashMap<>());
        }
        if (amount > 0) {
            addCodePlus(code, amount);
        } else {
            addCodeMinus(code, amount);
        }
    }

    private static void addCodePlus(String code, double amount) {
        addCode(codePlus.get(), code, amount);

//        log.warn("{} ==== {}  +  {}",code, codePlus.get().get(code),amount);
    }

    private static void addCodeMinus(String code, double amount) {
        addCode(codeMinus.get(), code, amount);
    }

    private static void addCode(Map<String, Double> codeMap, String code, double amount) {

        codeMap.merge(code, amount, Double::sum);

    }

    public static void delCode(){
        codePlus.remove();
        codeMinus.remove();
    }

    public static Map<String,Double> getCodePlus(){
        Map<String,Double> map = codePlus.get();
        if(map == null){
            map = new HashMap<>();
            codePlus.set(map);
        }
        return map;
    }

    public static Map<String,Double> getCodeMinus(){
        Map<String,Double> map = codeMinus.get();
        if(map == null){
            map = new HashMap<>();
            codeMinus.set(map);
        }
        return map;
    }

    public static Double getCodePlus(String code){
        return getCodePlus().get(code);
    }

    public static Double getCodeMinus(String code){
        return getCodeMinus().get(code);
    }

    public static double getAmount(List<String> codeList, boolean plus) {
        AtomicReference<Double> amount = new AtomicReference<>((double) 0);
        codeList.forEach(code -> {
            Double savaAmount = plus ?
                    FinanceResultService.getCodePlus(code)
                    : FinanceResultService.getCodeMinus(code);
            if (savaAmount != null) {
                amount.set(amount.get() + savaAmount);
            }
        });
        return amount.get();
    }
    public static boolean getAvailCode(List<String> codeList) {

        for (String code : codeList) {
            if (codePlus.get().get(code) != null){
                return true;
            }
            if (codeMinus.get().get(code) != null){
                return true;
            }
        }
        return false;
    }
}
