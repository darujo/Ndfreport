package ru.daru_jo.helper;

import org.apache.poi.ss.usermodel.IndexedColors;

public interface FontInterface {
    default IndexedColors getColorNumText(){
        return null;
    }

    default String getFontName(){
        return "Arial";
    }

    default Boolean getBold(){
        return null;
    }

    default Short getHeight(){
        return (short) 9;
    }
}
