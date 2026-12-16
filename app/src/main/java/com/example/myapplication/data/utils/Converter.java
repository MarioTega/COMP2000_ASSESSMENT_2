package com.example.myapplication.data.utils;
import androidx.room.TypeConverter;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;


public class Converter {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_ZONED_DATE_TIME;

    @TypeConverter
    public static ZonedDateTime toZonedDateTime(String value) {
        return value == null ? null : ZonedDateTime.parse(value, FORMATTER);
    }

    @TypeConverter
    public static String fromZonedDateTime(ZonedDateTime date) {
        return date == null ? null : date.format(FORMATTER);
    }
}
