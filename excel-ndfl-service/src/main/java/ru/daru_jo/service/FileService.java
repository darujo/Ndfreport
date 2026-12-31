package ru.daru_jo.service;

import jakarta.transaction.Transactional;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.async.DeferredResult;
import org.springframework.web.multipart.MultipartFile;
import ru.daru_jo.dto.file.FileDto;
import ru.daru_jo.entity.Order;
import ru.daru_jo.exceptions.ResourceNotFoundException;
import ru.daru_jo.exceptions.ResourceNotFoundRunTime;
import ru.daru_jo.integration.FileServiceIntegration;
import ru.daru_jo.service.db.OrderAccountService;
import ru.daru_jo.service.db.OrderService;
import ru.daru_jo.type.OrderStatusType;

import java.io.ByteArrayOutputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class FileService {
//    @Value("${file.save-into}")
//    private String pathSave;
//    private ScheduleService scheduleService;
    private OrderService orderService;
    private FileServiceIntegration fileServiceIntegration;
    private OrderAccountService orderAccountService;


    // todo сделать сохранение файлов
    public void saveFiles(Order order, List<MultipartFile> multipartFiles) {
        if (multipartFiles != null) {
            AtomicInteger num = new AtomicInteger();
            multipartFiles.forEach(multipartFile -> {
                try {
                    saveOrderFilePars(order.getUserNik(), order.getId(), (multipartFile.getOriginalFilename() == null ? "update" + num.incrementAndGet() : multipartFile.getOriginalFilename()), multipartFile.getResource());
                } catch (ResourceNotFoundException e) {
                    throw new ResourceNotFoundRunTime(e.getMessage());
                }
            });

            orderService.setStatus(order, OrderStatusType.LOAD);

        }
    }
//        File directory = new File(pathSave + "/" + order.getId());
//        boolean created = directory.mkdir();
//        if (created) {
//            log.info("Директория успешно создана {}/{}", pathSave, order.getId());
//        } else {
//            log.info("Не удалось создать директорию{}/{}", pathSave, order.getId());
//        }
//public void saveFiles(Order order){
//        AtomicInteger num = new AtomicInteger();
//        if (multipartFiles != null) {
//            multipartFiles.forEach(multipartFile -> {
//                        if (multipartFile.getOriginalFilename() == null) {
//                            num.getAndIncrement();
//                        }
//                        String fileName = pathSave + "/" + order.getId() + "/" + (multipartFile.getOriginalFilename() == null ? "update" + num : multipartFile.getOriginalFilename());
//                        try (FileOutputStream fileOutputStream = new FileOutputStream(fileName)) {
//                            fileOutputStream.write(multipartFile.getBytes());
//                            File file = new File(fileName);
//                            files.add(file);
//                        } catch (IOException e) {
//                            orderService.setStatus(order,OrderStatusType.ERROR_LOAD);
//                            log.error(e.getMessage(), e);
//
//                        }
//                    }
//            );
//        }
//        if(order.getStatus().equals(OrderStatusType.NEW.toString())) {
//            orderService.setStatus(order, OrderStatusType.LOAD);
//            scheduleService.addTaskPars(order, files);
//        }
//
//
//
//        return files;
//    }


    public void getOrderReport(String username, Long orderId, DeferredResult<ResponseEntity<byte[]>> deferredResult) {
        List<FileDto> fileDtoList = fileServiceIntegration.getFileList("Order",Long.toString(orderId));
        Set<Long> idSet = new HashSet<>(fileDtoList.stream().map(FileDto::getId).toList());
        Order order = orderService.findById(orderId).orElseThrow(() -> new ResourceNotFoundRunTime("нет такого заказа"));
        orderAccountService.findAll(order,null).forEach(orderAccount -> {
            List<FileDto> fileDtoListUser = fileServiceIntegration.getFileList("User", username + "_" + orderAccount.getYear());
            idSet.addAll(fileDtoListUser.stream().map(FileDto::getId).toList());
        });
        ResponseEntity<byte[]> proxy = fileServiceIntegration.getFile(idSet.stream().toList());
//        deferredResult.setErrorResult(new ResourceNotFoundRunTime("Замени меня"));
        deferredResult.setResult(proxy);
    }

    @Transactional
    public Order save(Order order, boolean admin, List<MultipartFile> files) {
        orderService.checkOrder(order,admin);

        if(!order.getStatus().equals(OrderStatusType.NEW.toString())
                && files != null && !files.isEmpty()){
            throw new ru.daru_jo.exceptions.ResourceNotFoundRunTime("Файлы можно добавлять только в новый заказ");
        }

        if (order.getId() == null){
            // Создадим заказ, чтобы получить id, и сделаем клон чтобы сработала смена статуса

                order = orderService.save(order,false);

        }
        saveFiles(order, files);
        if(order.getStatus().equals(OrderStatusType.NEW.toString())) {
            order.setStatus(OrderStatusType.LOAD);
        }
        return orderService.save(order,true);

    }

    @Autowired
    public void setOrderService(OrderService orderService) {
        this.orderService = orderService;
    }
//    @Autowired
//    public void setScheduleService(ScheduleService scheduleService) {
//        this.scheduleService = scheduleService;
//    }

    @Autowired
    public void setFileServiceIntegration(FileServiceIntegration fileServiceIntegration) {
        this.fileServiceIntegration = fileServiceIntegration;
    }

    @Autowired
    public void setOrderAccountService(OrderAccountService orderAccountService) {
        this.orderAccountService = orderAccountService;
    }

    public void saveUserFile(String userNik, @NonNull String year, String fileExcel, ByteArrayOutputStream outputStream) throws ResourceNotFoundException {
        fileServiceIntegration.sendFiles(userNik, "user", userNik + "_" + year, "Для вас", fileExcel, outputStream);

    }

    public void saveOrderFileResult(String userNik, Long id, String fileExcel, ByteArrayOutputStream outputStream) throws ResourceNotFoundException {
        fileServiceIntegration.sendFiles(userNik, "order", Long.toString(id), "Для вас", fileExcel, outputStream);
    }

    public void saveOrderFilePars(String userNik, Long id, String fileExcel, Resource outputStream) throws ResourceNotFoundException {
        fileServiceIntegration.sendFiles(userNik, "order", Long.toString(id), "pars", fileExcel, outputStream);
    }

    public List<FileDto> getFilePar(Order order) {
        return fileServiceIntegration.getFileList("order",Long.toString(order.getId()), "pars");
    }

    public byte[] getFile(Long fileId) {
        ResponseEntity<byte[]> responseEntity =fileServiceIntegration.getFile(List.of(fileId));
        return responseEntity.getBody();
    }
}
