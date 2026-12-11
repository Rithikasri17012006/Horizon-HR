package com.horizonhr.repository;

import com.horizonhr.calender.Holiday;

public class HolidayRepository
        extends InMemoryRepository<Holiday, String> {

    public HolidayRepository() {
        super(Holiday::getHolidayId);
    }
}
