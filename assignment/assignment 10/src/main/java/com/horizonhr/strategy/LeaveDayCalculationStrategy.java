package com.horizonhr.strategy;

import java.time.LocalDate;

/**
 * Strategy interface defining an interchangeable algorithm for counting leave days.
 */
public interface LeaveDayCalculationStrategy {

    int calculateDays(LocalDate startDate, LocalDate endDate);

    String getStrategyName();
}
