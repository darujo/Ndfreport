package ru.daru_jo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "expenditure")
public class Expenditure implements Movement {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "category")
    private String category; // DealType (Класс актива)
    @Column(name = "type")
    private String type; // Asset Category (Класс актива)
    @Column(name = "currencyCode")
    private String currencyName; //Currency (Валюта)
    @Column(name = "companyName")
    private String companyName; // Symbol (Символ)
    @Column(name = "timestamp")
    private LocalDate timestamp; // Date/Time (Дата/Время)
    @Column(name = "quantity")
    private Double quantity; // Quantity (Количество)
    @Column(name = "price")
    private Double price; // T. Price (Цена транзакции)
    @Column(name = "amount")
    private Double amountInCur; // Proceeds (стоимость)

    @Column(name = "commission")
    private Double commission; // Comm/Fee (Комиссия/плата)
    @ManyToOne
    @JoinColumn(name = "order_account_id")
    private OrderAccount orderAccount;
    @Column(name = "operation_type")
    private String operationType;
    @Column(name = "revenue_id")
    private Long revenueId;

}
