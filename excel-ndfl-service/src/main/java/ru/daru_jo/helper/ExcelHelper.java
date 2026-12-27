package ru.daru_jo.helper;


import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.Objects;

public class ExcelHelper {
    public static Workbook createWorkbook() {
            return new XSSFWorkbook();
    }

    public static Workbook readWorkbook(String filename) {
        try {
            return new XSSFWorkbook(new File(filename));
        } catch (IOException | InvalidFormatException e) {
            throw new RuntimeException(e);
        }

    }

    public static Workbook readWorkbookResource(String fileName) {
        try (InputStream in = ExcelHelper.class.getClassLoader().getResourceAsStream(fileName)) {

            return new XSSFWorkbook(Objects.requireNonNull(in));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void writeWorkbook(Workbook wb, String fileName) {
        try {
            FileOutputStream fileOut = new FileOutputStream(fileName);
           writeWorkbook(wb,fileOut);
        } catch (Exception e) {
            //Обработка ошибки
        }
    }
    public static void writeWorkbook(Workbook wb, OutputStream outputStream) {
        try {
            wb.write(outputStream);
            outputStream.close();
        } catch (Exception e) {
            //Обработка ошибки
        }
    }

    public static Sheet getSheet(Workbook wb, String name) {
        return wb.getSheet(name);
    }

    public static Sheet getSheet(Workbook wb, Integer number) {
        return wb.getSheetAt(number);
    }

    public static Sheet createNewList(Workbook wb, String nameList) {
        return createNewList(wb, nameList,null);
    }

    public static Sheet createNewList(Workbook wb, String nameList, Boolean landscape) {
        Sheet sheet = wb.createSheet(nameList);
        if(landscape != null) {
            sheet.getPrintSetup().setLandscape(true);
        }
        // При необходимости — размер бумаги (по умолчанию A4, вертикальный)
//        sheet.getPrintSetup().setPaperSize(XSSFPrintSetup.A4_PAPERSIZE);
        return sheet;
    }


//    public static void getUpdateRow(Sheet sheet, Consumer<Row> rowUpdater) {
//        Iterator<Row> rowIter = sheet.rowIterator();
//        while (rowIter.hasNext()) {
//            Row row = rowIter.next();
//            rowUpdater.accept(row);
//        }
//    }
//
//    public static void getUpdateCell(Row row, Consumer<Cell> cellUpdater) {
//        Iterator<Cell> cellIter = row.cellIterator();
//        while (cellIter.hasNext()) {
//            Cell cell = cellIter.next();
//            cellUpdater.accept(cell);
//        }
//    }

    public static Color getColor(ColorInterface color) {
        return new XSSFColor(new java.awt.Color(color.getRed(), color.getGreen(), color.getBlue()), null);
    }
    public static CellStyle getCellStyle(Workbook wb, StyleInterface style) {
        return getCellStyle(wb, style.getColor(), style.getFont(), style.getPositionText());
    }

    public static CellStyle getCellStyle(Workbook wb, ColorInterface color, FontInterface font, PositionTextInterface position) {
        if (position == null) {
            return getCellStyleColor(wb, getColor(color), getFont(wb,font), null, null, null);
        } else {
            return getCellStyleColor(wb, getColor(color), getFont(wb,font), position.getHorizontal(), position.getVertical(), position.getWrapText());
        }
    }

    public static CellStyle getCellStyleColor(Workbook wb, Color color, Font font, HorizontalAlignment horizontalAlignment, VerticalAlignment verticalAlignment, Boolean wrapText) {
        CellStyle cellStyle = wb.createCellStyle();
        if (color != null) {
            cellStyle.setFillBackgroundColor(color);
            cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            cellStyle.setFillForegroundColor(color);
        }
        if (font != null) {


            cellStyle.setFont(font);
        }
        if (horizontalAlignment != null) {
            cellStyle.setAlignment(horizontalAlignment);
        }
        if (verticalAlignment != null) {
            cellStyle.setVerticalAlignment(verticalAlignment);
        }
        if (wrapText != null) {
            cellStyle.setWrapText(wrapText);
        }

        return cellStyle;
    }
    public static Font getFont(Workbook wb, FontInterface font) {
        return ExcelHelper.getFont(wb, font.getColorNumText(), font.getFontName(), font.getBold(), font.getHeight());
    }
    public static Font getFont(Workbook wb, IndexedColors colorNumText, String fontName, Boolean bold, Short height) {
        Font font = wb.createFont();
        if (colorNumText != null) {
            font.setColor(colorNumText.getIndex());

        }
        if (bold != null) {
            font.setBold(bold);
        }
        if (height != null) {
            font.setFontHeightInPoints(height);
        }
        font.setFontName(fontName);
        return font;
    }
}
