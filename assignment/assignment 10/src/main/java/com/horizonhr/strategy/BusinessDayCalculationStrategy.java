package com.horizonhr.strategy;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Counts working weekdays only (Monday–Friday), excluding Saturdays and Sundays.
 */
public class BusinessDayCalculationStrategy implements LeaveDayCalculationStrategy {

    @Override
    public int calculateDays(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        int businessDays = 0;
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            DayOfWeek day = current.getDayOfWeek();
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
                businessDays++;
            }
            current = current.plusDays(1);
        }
        return businessDays;
    }

    @Override
    public String getStrategyName() {
        return "BUSINESS_DAYS";
    }
}
