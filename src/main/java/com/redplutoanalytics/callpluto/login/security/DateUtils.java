package com.redplutoanalytics.callpluto.login.security;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class DateUtils {

    public static LocalDateTime[] getDateRange(String timeFilter) {
        LocalDateTime now = LocalDateTime.now();
        return switch (timeFilter.toLowerCase()) {
            case "today" -> new LocalDateTime[]{now.with(LocalTime.MIN), now.with(LocalTime.MAX)};
            case "yesterday" -> {
                LocalDateTime yesterday = now.minusDays(1);
                yield new LocalDateTime[]{yesterday.with(LocalTime.MIN), yesterday.with(LocalTime.MAX)};
            }
            case "week" -> {
                LocalDateTime start = now.minusWeeks(1).with(LocalTime.MIN);
                LocalDateTime end = now.with(LocalTime.MAX);
                yield new LocalDateTime[]{start, end};
            }
            case "month" -> {
                LocalDateTime start = now.minusMonths(1).with(LocalTime.MIN);
                LocalDateTime end = now.with(LocalTime.MAX);
                yield new LocalDateTime[]{start, end};
            }
            default -> throw new IllegalArgumentException("Invalid time filter: " + timeFilter);
        };
    }

    public static LocalDateTime[] getPreviousRange(String timeFilter) {
        LocalDateTime[] currentRange = getDateRange(timeFilter);
        Duration range = Duration.between(currentRange[0], currentRange[1]);
        LocalDateTime end = currentRange[0].minusSeconds(1); 
        LocalDateTime start = end.minus(range);
        return new LocalDateTime[]{start, end};
    }

    public static LocalDate[] getDateRangeAsDate(String timeFilter) {
        LocalDateTime[] dateTimeRange = getDateRange(timeFilter);
        return new LocalDate[]{
            dateTimeRange[0].toLocalDate(),
            dateTimeRange[1].toLocalDate()
        };
    }
}
