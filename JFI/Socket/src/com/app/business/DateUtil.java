package com.app.business;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class DateUtil {
    public String today() {
        return LocalDate.now().toString();
    }

    public String formatDate(int year, int month, int day) {
        return LocalDate.of(year, month, day).toString();
    }

    public long daysBetween(int y1, int m1, int d1, int y2, int m2, int d2) {
        return ChronoUnit.DAYS.between(
                LocalDate.of(y1, m1, d1),
                LocalDate.of(y2, m2, d2));
    }
}