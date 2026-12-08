package com.codegym.taskflow.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public final class DateUtil {
    public static final String DATE_PATTERN = "dd/MM/uuuu";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN)
            .withResolverStyle(ResolverStyle.STRICT);

    private DateUtil() {
    }

    public static LocalDate parse(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Ngày hạn chót không được để rỗng");
        }
        return LocalDate.parse(text.trim(), FORMATTER);
    }

    public static String format(LocalDate date) {
        return date.format(FORMATTER);
    }

}
