package com.horizonhr.strategy;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Counts every calendar day inclusively, including weekends.
 */
public class CalendarDayCalculationStrategy implements LeaveDayCalculationStrategy {

    @Override
    public int calculateDays(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        return (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    @Override
    public String getStrategyName() {
        return "CALENDAR_DAYS";
    }
}
