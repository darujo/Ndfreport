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
import ru.daru_jo.type.OrderStatusType;

import java.util.List;

@RestController
@RequestMapping("/v1/order")
public class FileController {
    private FileService fileService;

    @Autowired
    public void setFileService(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("")
    public OrderDTO saveFile(@RequestPart(value = "file",required = false) List<MultipartFile> files,
                          @RequestParam(name = "order",required = false) OrderDTO orderDTO,
                          @RequestHeader(required = false) String username,
                          @RequestParam(name = "system_admin", defaultValue = "false") boolean admin){

//        admin = true;
        Order order = OrderConvertor.getOrder(orderDTO, username);
        if(order == null ){
            order = new Order(username,".", OrderStatusType.NEW.toString());
        }
        fileService.save(order, admin, files);
        return OrderConvertor.getOrderDto(order, null);
    }

    @GetMapping("/document")
    public DeferredResult<ResponseEntity<byte[]>> asyncDownload(@RequestParam(required = false) Long orderId,
                                                                  @RequestHeader String username) {
        DeferredResult<ResponseEntity<byte[]>> deferredResult = new DeferredResult<>(600000L); // 60-секундный таймаут
        fileService.getOrderReport(username, orderId, deferredResult);
        return deferredResult;
    }


}
