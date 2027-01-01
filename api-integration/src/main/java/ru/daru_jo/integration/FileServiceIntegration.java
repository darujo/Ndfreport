package ru.daru_jo.integration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import ru.daru_jo.dto.file.FileDto;
import ru.daru_jo.exceptions.ResourceNotFoundException;
import ru.daru_jo.exceptions.ResourceNotFoundRunTime;


import java.io.ByteArrayOutputStream;
import java.util.List;

@Slf4j
@Component
@ConditionalOnMissingClass
public class FileServiceIntegration extends ServiceIntegration {
    @Autowired
    public void setWebClient(WebClient webClientFile) {
        super.setWebClient(webClientFile);
    }

    public void sendFiles(String username, String objectType, String objectId, String dir, String fileName, ByteArrayOutputStream outputStream) throws ResourceNotFoundException {
        Resource fileResource = new ByteArrayResource(outputStream.toByteArray()) {
            @Override
            public String getFilename() {
                return fileName; // имя для самого Resource (как у FileSystemResource)
            }

            @Override
            public boolean isFile() {
                return true;
            }
        };
        sendFiles(username, objectType, objectId, dir, fileName, fileResource);
    }

    public void sendFiles(String username, String objectType, String objectId, String dir, String fileName, Resource fileResource) throws ResourceNotFoundException {
        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", fileResource)
                .filename(fileName) // имя в Content-Disposition части multipart
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));

        StringBuilder sb = new StringBuilder();
        addTeg(sb, "objectType", objectType.toLowerCase());
        addTeg(sb, "objectId", objectId);
        addTeg(sb, "dir", dir);
        addTeg(sb, "delDouble", true);
        try {
            webClient.post()
                    .uri(sb.toString())
                    .header("username", username)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(BodyInserters.fromMultipartData(builder.build())) // ключевая строка
                    .retrieve()
                    .bodyToFlux(Long.class)
                    .doOnError(throwable -> log.error(throwable.getMessage()))
                    .collectList()
                    .block();
        } catch (RuntimeException ex) {
            throw new ResourceNotFoundException("(api-file) не доступен подождите или обратитесь к администратору " + ex.getMessage());
        }
    }

    public ResponseEntity<byte[]> getFile(List<Long> fileId) {
        if (fileId == null || fileId.isEmpty()) {
            throw new ResourceNotFoundRunTime("Нет файлов");
        }
        StringBuilder sb = new StringBuilder();
        addTeg(sb, "fileId", fileId);

        ResponseEntity<byte[]> upstream = webClient.get()
                .uri("/document" + sb)
//                .accept(MediaType.APPLICATION_OCTET_STREAM)
                .retrieve()
                .onStatus(httpStatus -> httpStatus.value() == HttpStatus.NOT_FOUND.value(),
                        cR -> getMessage(cR, "Что-то пошло не так не удалось получить платежи"))

//                .bodyToMono(new ParameterizedTypeReference<MultiValueMap<String, Part>>() {
//    })
                .toEntity(byte[].class)
                .doOnError(throwable -> log.error(throwable.getMessage()))
                .block();

        if (upstream != null) {
            return ResponseEntity
                    .status(upstream.getStatusCode())
                    .headers(h -> h.addAll(upstream.getHeaders()))
                    .body(upstream.getBody());
        } else {
            return ResponseEntity.internalServerError().build();
        }
    }
    public List<FileDto> getFileList(String objectType, String objectId) {
        return getFileList(objectType, objectId, null);
    }
    public List<FileDto> getFileList(String objectType, String objectId, String dir) {

        StringBuilder sb = new StringBuilder();
        addTeg(sb, "objectType", objectType.toLowerCase());
        addTeg(sb, "objectId", objectId);
        addTeg(sb, "dir", dir);

        return webClient.get()
                .uri("/documents" + sb)
                .retrieve()
                .onStatus(httpStatus -> httpStatus.value() == HttpStatus.NOT_FOUND.value(),
                        cR -> getMessage(cR, "Что-то пошло не так не удалось получить платежи"))

                .bodyToFlux(FileDto.class)
                .doOnError(throwable -> log.error(throwable.getMessage()))
                .collectList().block();
    }


}
