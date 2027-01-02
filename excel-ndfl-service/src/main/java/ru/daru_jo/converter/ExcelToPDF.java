package ru.daru_jo.converter;

import jakarta.annotation.PostConstruct;
import org.jodconverter.core.DocumentConverter;
import org.jodconverter.core.office.OfficeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.io.File;
import java.nio.file.Path;


@Service
public class ExcelToPDF {

    private final DocumentConverter converter;

    @Autowired
    public ExcelToPDF(DocumentConverter converter) {
        this.converter = converter;
    }

    @PostConstruct
    public void init(){

        try {
            toPdf(Path.of("c:\\11\\6_2024.xlsx").toFile(),Path.of("c:\\11\\ss2.pdf").toFile());
        } catch (OfficeException e) {
            throw new RuntimeException(e);
        }
    }

    public void toPdf(File source, File target) throws OfficeException {
        converter.convert(source).to(target).execute();
    }
}
