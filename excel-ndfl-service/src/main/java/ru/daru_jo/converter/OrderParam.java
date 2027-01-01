package ru.daru_jo.converter;

import org.springframework.boot.json.JsonParseException;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ru.daru_jo.dto.OrderDTO;
import tools.jackson.databind.ObjectMapper;

@Component
public class OrderParam implements Converter<String, OrderDTO> {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public OrderDTO convert(String source) {
        try {
            return mapper.readValue(source, OrderDTO.class);
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("Некорректный JSON для OrderDTO", e);
        }
    }
}

