package ru.daru_jo.service.db;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import ru.daru_jo.dto.OrderStatusDTO;
import ru.daru_jo.dto.PayDTO;
import ru.daru_jo.entity.Order;
import ru.daru_jo.exceptions.ResourceNotFoundException;
import ru.daru_jo.integration.PayServiceIntegration;
import ru.daru_jo.repository.OrderRepository;
import ru.daru_jo.service.ScheduleService;
import ru.daru_jo.specifications.Specifications;
import ru.daru_jo.type.OrderStatusType;
import ru.daru_jo.exceptions.ResourceNotFoundRunTime;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class OrderService {
    private OrderRepository orderRepository;
    private PayServiceIntegration payServiceIntegration;

    public synchronized Order save(Order order, boolean nextStatus) {
//        checkOrder(order, admin);
        order = orderRepository.save(order);
        if (nextStatus) {
            ScheduleService.getInstance().nextStatus(order);
        }
        return order;
    }

    public Order getOrder(Long id) {
        return findById(id).orElseThrow(() -> new ResourceNotFoundRunTime("Не найден заказ с номером " + id));
    }

    public void checkOrderAndUpd(Order order, boolean admin) {
        if (order.getId() == null) {
            try {
                OrderStatusType.valueOf(order.getStatus());
            } catch (IllegalArgumentException exception) {
                throw new ResourceNotFoundRunTime("Не известный статус" + order.getStatus());
            }
        } else {
            Order orderSave = getOrder(order.getId());
            if (!admin
                    && !order.getStatus().equals(orderSave.getStatus())
                    && !orderSave.getStatus().equals(OrderStatusType.NEW.toString())
                    && !order.getStatus().equals(OrderStatusType.CALCULATE.toString())) {
                throw new ResourceNotFoundRunTime(" Статус заказа менять нельзя");
            }
            order.setCount(orderSave.getCount());
            order.setYearList(orderSave.getYearList());
            order.setTimestamp(orderSave.getTimestamp());
            order.setUserNik(orderSave.getUserNik());
            order.setOrderAccountList(orderSave.getOrderAccountList());
        }
    }

    public List<Order> findAll(String userNik) {
        return findAll(userNik, null);
    }

    public List<Order> findAll(OrderStatusType statusType) {
        return findAll(null, statusType.toString());
    }

    public List<Order> findAll(String userNik, String statusType) {
        Specification<Order> sp = Specifications.eq(null, "userNik", userNik);
        sp = Specifications.eq(sp, "status", statusType);
        return orderRepository.findAll(sp, Sort.by(Sort.Direction.DESC, "id"));
    }

    public Optional<Order> findById(long id) {
        return orderRepository.findById(id);
    }

    public void deleteOrder(long id) {
        throw new ResourceNotFoundRunTime("удаление не возможно из-за отсутсвием реализации" + id);

    }

    public Page<Order> getOrderList(String username) {
        Specification<Order> sp = Specification.unrestricted();
        sp = Specifications.eq(sp, "userNik", username);

        return new PageImpl<>(orderRepository.findAll(sp, Sort.by("userNik").and(Sort.by("id"))));
    }


    @Transactional
    public PayDTO getPay(Order order) {
        try {
            PayDTO payDTO = payServiceIntegration.getPay(order.getId());
            if (payDTO.getIsCompleted() && order.getStatus() != null && order.getStatus().equals(OrderStatusType.PAY.toString())) {
                setStatus(order, OrderStatusType.READY);
            } else if (!payDTO.getIsCompleted() && order.getStatus() != null && order.getStatus().equals(OrderStatusType.READY.toString())) {
                setStatus(order, OrderStatusType.PAY);
            }

            return payDTO;
        } catch (ResourceNotFoundException ex) {
//            try {
//                return payServiceIntegration.sendPay(new PayDTO(null, null, order.getId(), getPay(order.getCount()), "Оплата заказа " + order.getId(), null, null, null, null));
//
//            } catch (ResourceNotFoundRunTime ex) {
            log.info(ex.getMessage());
            return null;
//            }
        }

    }

    public static double getPay(Integer count) {
        double sum;
        if (count == null || count == 0) {
            sum = 0;
        } else if (count < 100) {
            sum = 2000;
        } else if (count < 200) {
            sum = 3500;
        } else if (count < 400) {
            sum = 4500;
        } else if (count < 600) {
            sum = 6000;
        } else if (count < 1000) {
            sum = 7500;
        } else if (count < 2000) {
            sum = 9500;
        } else if (count < 4000) {
            sum = 12500;
        } else {
            sum = 15000;
        }
        return sum;
    }

    @Transactional
    public void setStatus(Order order, OrderStatusType orderStatus) {
        order = getOrder(order.getId());
        order.setStatus(orderStatus);
        save(order, true);
    }

    public String getStatus(Long orderId) {
        return findById(orderId).orElseThrow(() -> new ResourceNotFoundRunTime("нет его")).getStatus();
    }

    @Autowired
    public void setOrderRepository(OrderRepository orderAccountRepository) {
        this.orderRepository = orderAccountRepository;
    }

    @Autowired
    public void setPayServiceIntegration(PayServiceIntegration payServiceIntegration) {
        this.payServiceIntegration = payServiceIntegration;
    }

    public List<OrderStatusDTO> getListStatus() {
        List<OrderStatusDTO> statusDTOList = new ArrayList<>();
        for (OrderStatusType statusType : OrderStatusType.values()) {
            statusDTOList.add(
                    new OrderStatusDTO(
                            statusType.toString(),
                            statusType.getName(),
                            statusType.isView(),
                            statusType.isPay(),
                            statusType.isDocumentGet(),
                            ScheduleService.getInstance().statusCalc(statusType) != null)
                );
        }
        return statusDTOList;
    }
}