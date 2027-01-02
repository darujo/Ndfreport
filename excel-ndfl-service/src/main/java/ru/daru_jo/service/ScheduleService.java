package ru.daru_jo.service;

import jakarta.annotation.PostConstruct;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.daru_jo.dto.PayDTO;
import ru.daru_jo.entity.Order;
import ru.daru_jo.entity.OrderAccount;
import ru.daru_jo.exceptions.ResourceNotFoundException;
import ru.daru_jo.exceptions.ResourceNotFoundRunTime;
import ru.daru_jo.integration.PayServiceIntegration;
import ru.daru_jo.model.RunnableNotException;
import ru.daru_jo.service.db.OrderAccountService;
import ru.daru_jo.service.db.OrderService;
import ru.daru_jo.type.OrderStatusType;

import java.io.*;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

@Slf4j
@Service
public class ScheduleService implements AutoCloseable {
    private ParserCSVService parserCSVService;
    private OrderAccountService orderAccountService;
    private OrderService orderService;
    private PayServiceIntegration payServiceIntegration;
    private IncomeService incomeService;
//    private FileServiceIntegration fileServiceIntegration;


    private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(3);
    private FileService fileService;
    private static ScheduleService INSTANCE;

    public static ScheduleService getInstance() {
        return INSTANCE;
    }

    private static int minute = 0 ;

    @PostConstruct
    public void init() {
        INSTANCE = this;
        for (OrderStatusType statusType : OrderStatusType.values()) {
            Consumer<Order> consumer = statusCalc(statusType);
            if (consumer != null) {
                List<Order> orderList = orderService.findAll(statusType);

                orderList.forEach(order-> {
                    consumer.accept(order);
                    minute++;
                });

            }
        }
        minute = 0;
    }

    public void nextStatus(@NonNull Order order) {
        Consumer<Order> consumer = statusCalc(OrderStatusType.valueOf(order.getStatus()));
        if (consumer != null) {
            consumer.accept(order);
        }
    }

    public Consumer<Order> statusCalc(@NonNull OrderStatusType status) {
        if (status.equals(OrderStatusType.LOAD) || status.equals(OrderStatusType.RE_LOAD)) {
            return this::addTaskPars;
        } else if (status.equals(OrderStatusType.CALCULATE)) {
            return this::calcOrder;
        } else if (status.equals(OrderStatusType.ACCOUNT)) {
            return this::addPay;
        } else if (status.equals(OrderStatusType.CALCULATE_YEAR)) {
            return this::calcOrderYear;
        } else if (status.equals(OrderStatusType.RE_CALCULATE)) {
            return this::calcOrder;
        }
        return null;
    }

    public void addTaskPars(Order order) {
        if (order.getStatus().equals(OrderStatusType.LOAD.toString()) || order.getStatus().equals(OrderStatusType.RE_LOAD.toString())) {
            addTask(getTaskParsFiles(order));
        }
    }


    @Override
    public void close() {
        // Корректное завершение
        executor.shutdown();
        try {
            while (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                log.info("ScheduleService stop");
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
    }

    private void addTask(RunnableNotException runnable) {
        executor.schedule(runnable, minute, TimeUnit.MINUTES);
    }


    private RunnableNotException getTaskParsFiles(Order order) {
        Runnable runnable = () -> {
            log.info("Pars Start order {}", order.getId());
            AtomicInteger count = new AtomicInteger();
            AtomicBoolean loadError = new AtomicBoolean(false);
            orderAccountService.delete(order);
            try {


                fileService.getFilePar(order)
                        .parallelStream().forEach(fileDto ->
                        {
                            OrderAccount orderAccount = new OrderAccount();
                            orderAccount.setOrder(order);
                            orderAccountService.save(orderAccount);
                            order.getOrderAccountList().add(orderAccount);
                            orderService.save(order, false);

                            try {
                                byte[] bytes = fileService.getFile(fileDto.getId());
                                count.set(count.get() + parserCSVService.readDataLineByLine(orderAccount, new InputStreamReader(new ByteArrayInputStream(bytes)), order.getDelimDouble()));
                                if (order.getYearList() == null) {
                                    order.setYearList(new ArrayList<>());
                                }
                                if (!order.getYearList().contains(orderAccount.getYear())) {
                                    order.getYearList().add(orderAccount.getYear());
                                }
                                loadError.set(loadError.get() || orderAccount.getError() != null);
//                    orderService.save(order);


                            } catch (ResourceNotFoundRunTime ex) {
                                log.error("Ошибка загрузки файлов заказа {} по счету {}", order.getId(), orderAccount.getId(), ex);
                                log.error("Ошибка выставления счета по заказу {}", order.getId(), ex);
                                orderAccount.setError(ex.getMessage());
                                orderAccountService.save(orderAccount);
                                orderService.setStatus(order, OrderStatusType.LOAD_ERROR);
                                throw new RuntimeException(ex);
                            }
                        });
                if (loadError.get()) {
                    orderService.setStatus(order, OrderStatusType.LOAD_ERROR);

                } else {
                    order.setCount(count.get());
                    orderService.save(order, false);
                    if(orderService.getStatus(order.getId()).equals(OrderStatusType.RE_LOAD.toString())){
                        orderService.setStatus(order, OrderStatusType.RE_CALCULATE);
                    } else {
                        orderService.setStatus(order, OrderStatusType.CALCULATE);
                    }
                }
            } catch (RuntimeException ex) {
                log.error("Ошибка загрузки файлов заказа {}", order.getId(), ex);
                orderService.setStatus(order, OrderStatusType.LOAD_ERROR);
            } finally {
                log.info("Pars End order {}", order.getId());
            }
//            nextStatus(order);


        };


        return new RunnableNotException(runnable);
    }

    private void calcOrder(Order order) {
        List<OrderAccount> orderAccountList = orderAccountService.findAll(order, null);
        addTask(calcReport(order, orderAccountList));

//        nextStatus(order);
    }

    private void calcOrderYear(Order order) {
        Runnable runnable = () -> {
            log.info("Calc year Start order {}", order.getId());
            List<OrderAccount> orderAccountList = orderAccountService.findAll(order, null);
            Set<String> yearSet = new HashSet<>();
            orderAccountList.forEach(orderAccount -> yearSet.add(orderAccount.getYear()));
            yearSet.forEach(year ->

                    calcReportYear(
                            year,
                            order,
                            orderAccountService.findAll(
                                    orderService.findAll(
                                                    order.getUserNik())
                                            .stream()
                                            .filter(order1 ->
                                                    orderService.getPay(order1) != null && orderService.getPay(order1).getIsCompleted())
                                            .toList(), year)));
            if (orderService.getStatus(order.getId()).equals(OrderStatusType.CALCULATE_YEAR.toString())){
                orderService.setStatus(order, OrderStatusType.READY);

            }
//        nextStatus(order);
            log.info("Calc year END order {}", order.getId());
        };
        addTask(new RunnableNotException(runnable));
    }

    private void addPay(Order order) {
        addTask(getPay(order));
    }

    private RunnableNotException getPay(Order order) {
        Runnable runnable = () -> {
            log.info("Pay order {}", order.getId());

            try {
                payServiceIntegration.sendPay(new PayDTO(null, null, order.getId(), OrderService.getPay(order.getCount()), "Оплата заказа " + order.getId(), null, null, null, null));
                orderService.setStatus(order, OrderStatusType.PAY);
            } catch (ResourceNotFoundRunTime ex) {
                log.error("Ошибка выставления счета по заказу {}", order.getId(), ex);
                throw new ResourceNotFoundRunTime("Сервис оплаты не доступен попробуйте позже");
            }
            log.info("Pay END order {}", order.getId());
        };
        return new RunnableNotException(runnable);
    }

//    // todo Переделать на сбор файлов
//    public void getOrderReport(String username, List<Long> orderIdList, DeferredResult<ResponseEntity<Resource>> deferredResult) {
//        List<Order> orderList;
//        if (orderIdList == null || orderIdList.isEmpty()) {
//            orderList = orderService.findAll(username);
//        } else {
//            orderList = orderIdList.stream().map(id -> orderService.findById(id).orElseThrow(() -> new ResourceNotFoundRunTime("Не найден заказ с id =" + id))).toList();
//        }
//        orderList = orderList.stream().filter(order ->
//                orderService.getPay(order) != null && orderService.getPay(order).getIsCompleted()).toList();
//
//        // todo убрать
//        if (orderList.isEmpty()) {
//            deferredResult.setErrorResult(new ResourceNotFoundRunTime("Заказ еще не оплачен."));
//        } else {
//            Map<String, Map<String, OrderAccount>> yearAccountOrder = new HashMap<>();
//            orderAccountService
//                    .findAll(orderList, null)
//                    .forEach(orderAccount -> {
//                        Map<String, OrderAccount> accountMap = yearAccountOrder.computeIfAbsent(orderAccount.getYear(), k -> new HashMap<>());
//                        OrderAccount orderAccountSave = accountMap.get(orderAccount.getAccount());
//                        if (orderAccountSave == null || orderAccountSave.getOrder().getId() < orderAccount.getOrder().getId()) {
//                            accountMap.put(orderAccount.getAccount(), orderAccount);
//                        }
//
//                    });
//            List<OrderAccount> orderAccountList = new ArrayList<>();
//            yearAccountOrder.values().forEach(accountOrderAccountMap -> orderAccountList.addAll(accountOrderAccountMap.values()));
//            getOrderReport(orderAccountList, deferredResult);
//
//        }
//    }

//    public void getOrderReport(List<OrderAccount> orderAccountList, DeferredResult<ResponseEntity<Resource>> deferredResult) {
//        executor.schedule(getTaskOrderReport(orderAccountList, null, deferredResult), 1, TimeUnit.SECONDS);
//
//    }

//    @Value("${file.save-report}")
//    private String pathSaveReport;

    private void calcReportYear(@NonNull String year, @NonNull Order orderSetStatus, List<OrderAccount> orderAccountList) {
        try {
            log.info("Calc year Start order {} {}", orderSetStatus.getId(), year);
            String fileExcel = year + ".xlsx";
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            incomeService.dump(outputStream, orderAccountList, year);
            try {
                fileService.saveUserFile(orderSetStatus.getUserNik(), year, fileExcel, outputStream);
            } catch (ResourceNotFoundException ex) {
                log.error("Ошибка при расчете отчетов за год {} заказ {} ", year, orderSetStatus.getId(), ex);
                orderService.setStatus(orderSetStatus, OrderStatusType.CALCULATE_YEAR_ERROR);
            }
        } finally {
            log.info("Calc year END order {} {}", orderSetStatus.getId(), year);
        }

    }

    private RunnableNotException calcReport(@NonNull Order order, List<OrderAccount> orderAccountList) {
        Runnable runnable = () -> {
            try {
                log.info("Calc Start order {}", order.getId());
                Set<String> yearSet = new HashSet<>();
                orderAccountList.forEach(orderAccount -> yearSet.add(orderAccount.getYear()));

                if (yearSet.isEmpty()) {
                    orderService.setStatus(order, OrderStatusType.CALCULATE_ERROR);
                    log.warn("Нет данных для отчета заказ {}", order.getId());
                    return;
                }
                yearSet.forEach(yearSave -> {
                            try {


                                String fileExcel = order.getId() + "_" + yearSave + ".xlsx";
                                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                                incomeService.dump(outputStream, orderAccountList, yearSave);
                                try {
                                    fileService.saveOrderFileResult(order.getUserNik(), order.getId(), fileExcel, outputStream);
                                    orderService.setStatus(order, OrderStatusType.READY);
                                } catch (ResourceNotFoundException ex) {
                                    log.error("Не удалось сохранить файл заказ {}", order.getId(), ex);
                                    orderService.setStatus(order, OrderStatusType.CALCULATE_ERROR);
                                }
                            } catch (RuntimeException ex) {
                                log.error("Ошибка при расчете отчетов за год {} заказ {} ", yearSave, order.getId(), ex);
                                orderService.setStatus(order, OrderStatusType.CALCULATE_ERROR);
                            }
                        }
                );
                if (order.getStatus().equals(OrderStatusType.CALCULATE.toString())) {
                    orderService.setStatus(order, OrderStatusType.ACCOUNT);
                } else if (order.getStatus().equals(OrderStatusType.RE_CALCULATE.toString())) {
                    orderService.setStatus(order, OrderStatusType.CALCULATE_YEAR);
                }
            } catch (RuntimeException ex) {
                log.error("Ошибка при расчете заказа {}", order.getId(), ex);

                orderService.setStatus(order, OrderStatusType.CALCULATE_ERROR);
            } finally {
                log.info("Calc END order {}", order.getId());
            }
        };
        return new RunnableNotException(runnable);
    }
//    public RunnableNotException getTaskOrderReport(List<OrderAccount> orderAccountList, List<String> years, DeferredResult<ResponseEntity<Resource>> deferredResult) {
//        Runnable runnable = () -> {
//            String fileName;
//            Set<String> yearSet = new HashSet<>();
//            if (years != null && !years.isEmpty()) {
//                yearSet.addAll(years);
//            } else {
//                orderAccountList.forEach(orderAccount -> yearSet.add(orderAccount.getYear()));
//            }
//            if (yearSet.isEmpty()) {
//                throw new ResourceNotFoundRunTime("Нет данных для отчета");
//            }
//            if (yearSet.size() == 1) {
//                String year = yearSet.stream().findFirst().get();
//                fileName = year + ".xlsx";
//                incomeService.dump(pathSaveReport + fileName, orderAccountList, year);
//            } else {
//                fileName = "ndfl.zip";
//                FileOutputStream fileOut;
//                try {
//                    fileOut = new FileOutputStream(pathSaveReport + fileName);
//                } catch (FileNotFoundException e) {
//                    throw new RuntimeException(e);
//                }
//                try (ZipOutputStream zipOut = new ZipOutputStream(fileOut)) {
//                    yearSet.forEach(year -> {
//                                String fileExcel = year + ".xlsx";
//                                incomeService.dump(pathSaveReport + fileExcel, orderAccountList, year);
//                                ZipEntry ze = new ZipEntry(fileExcel);
//                                try {
//                                    zipOut.putNextEntry(ze);
//
//                                    Files.copy(Path.of(pathSaveReport + fileExcel), zipOut);
//                                    zipOut.closeEntry();
//                                } catch (IOException e) {
//                                    throw new RuntimeException(e);
//                                }
//                            }
//                    );
//                } catch (IOException e) {
//                    throw new RuntimeException(e);
//                }
//            }
//            MimetypesFileTypeMap fileTypeMap = new MimetypesFileTypeMap();
//            String contentType = fileTypeMap.getContentType(fileName);
//            log.info(contentType);
//            File file = new File(pathSaveReport + fileName);
//            try {
//
//                InputStreamResource resource = new InputStreamResource(new FileInputStream(file));
//                deferredResult.setResult(ResponseEntity.ok()
//                        .contentType(MediaType.parseMediaType(contentType))
//                        .header(HttpHeaders.CONTENT_DISPOSITION,
//                                "attachment; filename=\"" + fileName + "\"")
//                        .contentLength(file.length())
//                        .body(resource));
//            } catch (FileNotFoundException e) {
//                throw new RuntimeException(e);
//            }
//
//        };
//
//        return new RunnableNotException(runnable);
//    }

    @Autowired
    public void setIncomeService(IncomeService incomeService) {
        this.incomeService = incomeService;
    }

    @Autowired
    public void setPayServiceIntegration(PayServiceIntegration payServiceIntegration) {
        this.payServiceIntegration = payServiceIntegration;
    }

    @Autowired
    public void setParserCSVService(ParserCSVService parserCSVService) {
        this.parserCSVService = parserCSVService;
    }

    @Autowired
    public void setOrderAccountService(OrderAccountService orderAccountService) {
        this.orderAccountService = orderAccountService;
    }

    @Autowired
    public void setOrderService(OrderService orderService) {
        this.orderService = orderService;
    }

    @Autowired
    public void setFileService(FileService fileService) {
        this.fileService = fileService;
    }
}