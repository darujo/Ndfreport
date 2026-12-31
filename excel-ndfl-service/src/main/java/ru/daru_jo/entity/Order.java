package ru.daru_jo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import ru.daru_jo.type.OrderStatusType;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@Data
@Entity
@Table(name = "order_ndfl")
@AllArgsConstructor
public class Order {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_nik")
    private String userNik;

    @Column(name = "timestamp")
    private Timestamp timestamp;

    @Column(name = "years")
    private List<String> yearList;

    @Column(name = "count")
    private Integer count;

    @OneToMany(mappedBy = "order", fetch = FetchType.EAGER)
    private List<OrderAccount> orderAccountList;
    @Column(name = "delim_double")
    private String delimDouble;

    @Column(name = "status")
    private String status;

    public Order(String userNik, String delimDouble, String status) {
        this.userNik = userNik;
        this.timestamp = new Timestamp(System.currentTimeMillis());
        this.orderAccountList = new ArrayList<>();
        this.delimDouble = delimDouble;
        this.status = status;
    }

    public Order(Long id, String userNik, String delimDouble, String status) {
        this.id = id;
        this.userNik = userNik;
        this.timestamp = new Timestamp(System.currentTimeMillis());
        this.orderAccountList = new ArrayList<>();
        this.delimDouble = delimDouble;
        this.status = status;
    }

    public void setStatus(OrderStatusType status) {
        this.status = status.toString();
    }
}
