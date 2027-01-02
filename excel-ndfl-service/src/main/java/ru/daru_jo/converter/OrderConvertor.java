package ru.daru_jo.converter;

import lombok.extern.slf4j.Slf4j;
import ru.daru_jo.dto.OrderDTO;
import ru.daru_jo.entity.Order;
import ru.daru_jo.type.OrderStatusType;

@Slf4j
public class OrderConvertor {

    public static OrderDTO getOrderDto(Order order, Boolean pay) {
        String statusName = null;
        try {

            // todo вернуть вывод в лог
            statusName = OrderStatusType.valueOf(order.getStatus()).getName();
        } catch (IllegalArgumentException ex) {
//            log.warn("Неизвестный статус {} {}", order.getStatus(), ex.getMessage());
        } catch (NullPointerException ex){
//            log.warn("Нет статус у заказа {} {}", order.getStatus(), ex.getMessage());
        }
        return new OrderDTO(order.getId(), order.getUserNik(), order.getTimestamp(), order.getYearList(), pay, order.getStatus(), statusName, order.getDelimDouble(), order.getCount());
    }

    public static Order getOrder(OrderDTO orderDTO, String username) {
        if (orderDTO == null) {
            return null;
        }
        return new Order(
                orderDTO.getId(),
                username,
                orderDTO.getDelimDouble() == null ? "." : orderDTO.getDelimDouble(),
                orderDTO.getStatus());
    }
}
