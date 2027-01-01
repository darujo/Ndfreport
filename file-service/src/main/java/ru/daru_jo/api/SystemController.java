package ru.daru_jo.api;

import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.daru_jo.TestAndShutdownController;


@RestController()
@RequestMapping("/v1/file")
@Log4j2
public class SystemController extends TestAndShutdownController {
}
