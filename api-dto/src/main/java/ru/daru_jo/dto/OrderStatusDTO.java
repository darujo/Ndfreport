package ru.daru_jo.dto;

import lombok.Getter;

@Getter
public class OrderStatusDTO {
    private final String code;
    private final String name;
    private final boolean view;
    private final boolean pay;
    private final boolean documentGet;
    private final boolean wait;

    public OrderStatusDTO(String code, String name, boolean view, boolean pay, boolean documentGet, boolean wait) {
        this.code = code;
        this.name = name;
        this.view = view;
        this.pay = pay;
        this.documentGet = documentGet;
        this.wait = wait;
    }
}
