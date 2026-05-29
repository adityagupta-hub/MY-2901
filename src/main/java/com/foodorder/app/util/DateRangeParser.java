package com.foodorder.app.util;

import com.foodorder.app.exception.BadRequestException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;

public final class DateRangeParser {

    private DateRangeParser() {
    }

    public static Instant parseStartDate(String date) {
        try {
            return LocalDate.parse(date).atStartOfDay().toInstant(ZoneOffset.UTC);
        } catch (DateTimeParseException e) {
            throw new BadRequestException("Invalid start date format. Use ISO-8601 date (yyyy-MM-dd)");
        }
    }

    public static Instant parseEndDate(String date) {
        try {
            return LocalDate.parse(date).plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).minusMillis(1);
        } catch (DateTimeParseException e) {
            throw new BadRequestException("Invalid end date format. Use ISO-8601 date (yyyy-MM-dd)");
        }
    }
}
