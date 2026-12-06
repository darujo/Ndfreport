package ru.daru_jo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.web.reactive.function.client.WebClient;

import ru.daru_jo.properties.CbrServiceProperty;

@Configuration
@PropertySource("classpath:integration.properties")
@EnableConfigurationProperties(
        CbrServiceProperty.class
)
public class AppConfigCbr extends WebClientConfig {
    private ru.daru_jo.properties.CbrServiceProperty cbrServiceProperty;
    @Autowired
    public void setCbrServiceProperty(CbrServiceProperty calendarServiceProperty){
        this.cbrServiceProperty = calendarServiceProperty;
    }

    @Bean
    public WebClient webClientCbr(){
        return webClient(cbrServiceProperty);
    }
}
