package com.example.myapplication.data.utils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Shared formatting helpers for booking dates and hourly slot windows. */
public final class SlotTimeFormatter {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yy", Locale.getDefault());
    private static final DateTimeFormatter DAY_LABEL_FORMAT =
            DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault());
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault());

    private SlotTimeFormatter() {}

    public static String formatDate(ZonedDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATE_FORMAT);
    }

    public static String formatDayLabel(LocalDate date) {
        return date == null ? "" : date.format(DAY_LABEL_FORMAT);
    }

    public static String formatWindow(ZonedDateTime start, ZonedDateTime end) {
        if (start == null || end == null) return "";
        return start.format(TIME_FORMAT) + " to " + end.format(TIME_FORMAT);
    }

    public static ZonedDateTime atHour(LocalDate date, int hour) {
        return date.atTime(hour, 0).atZone(ZoneId.systemDefault());
    }
}
