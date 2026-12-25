package ru.daru_jo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.DeferredResult;
import org.springframework.web.multipart.MultipartFile;
import ru.daru_jo.converter.OrderConvertor;
import ru.daru_jo.dto.OrderDTO;
import ru.daru_jo.entity.Order;
import ru.daru_jo.service.FileService;
import ru.daru_jo.service.db.OrderService;

import java.util.List;

@RestController
@RequestMapping("/v1/order")
public class FileController {
    private FileService fileService;
    private OrderService orderService;

    @Autowired
    public void setFileService(FileService fileService) {
        this.fileService = fileService;
    }

    @Autowired
    public void setOrderService(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("")
    public Order saveFile(@RequestPart("file") List<MultipartFile> files,
                          @RequestPart(name = "order",required = false) OrderDTO orderDTO,
                          @RequestHeader(required = false) String username,
                          @RequestParam(name = "system_admin", defaultValue = "false") boolean admin){
        Order order = OrderConvertor.getOrder(orderDTO, username);
        orderService.save(order,admin, files);
        return order;
    }

    @GetMapping("/document")
    public DeferredResult<ResponseEntity<byte[]>> asyncDownload(@RequestParam(required = false) Long orderId,
                                                                  @RequestHeader String username) {
        DeferredResult<ResponseEntity<byte[]>> deferredResult = new DeferredResult<>(600000L); // 60-секундный таймаут
        fileService.getOrderReport(username, orderId, deferredResult);
        return deferredResult;
    }


}
