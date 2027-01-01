package ru.daru_jo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.web.reactive.function.client.WebClient;
import ru.daru_jo.properties.FileServiceProperty;
import ru.daru_jo.properties.ServiceProperty;

@Configuration
@PropertySource("classpath:integration.properties")
@EnableConfigurationProperties(
        FileServiceProperty.class
)
public class AppConfigFile extends WebClientConfig {
    private ServiceProperty fileServiceProperty;
    @Autowired
    public void setFileServiceProperty(FileServiceProperty fileServiceProperty){
        this.fileServiceProperty = fileServiceProperty;
    }

    @Bean
    public WebClient webClientFile(){
        return webClient(fileServiceProperty);
    }
}
