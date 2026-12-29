package ru.daru_jo.converter;

import ru.daru_jo.dto.OrderDTO;
import ru.daru_jo.entity.Order;

public class OrderConvertor {

    public static OrderDTO getOrderDto(Order order, Boolean pay) {
        return new OrderDTO(order.getId(), order.getUserNik(), order.getTimestamp(), order.getYearList(), pay, order.getStatus(), order.getDelimDouble());
    }

    public static Order getOrder(OrderDTO orderDTO, String username) {
        if (orderDTO == null){
            return null;
        }
        return new Order(
                orderDTO.getId(),
                username,
                orderDTO.getDelimDouble() == null ? "." : orderDTO.getDelimDouble(),
                orderDTO.getStatus());
    }
}
