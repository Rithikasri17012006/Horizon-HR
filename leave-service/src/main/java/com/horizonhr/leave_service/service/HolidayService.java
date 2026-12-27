package com.horizonhr.leave_service.service;

import com.horizonhr.leave_service.entity.Holiday;
import com.horizonhr.leave_service.repository.HolidayRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class HolidayService {

    private final HolidayRepository holidayRepository;

    public HolidayService(HolidayRepository holidayRepository) {
        this.holidayRepository = holidayRepository;
    }

    public Holiday addHoliday(Holiday holiday) {
        if (holidayRepository.existsById(holiday.getHolidayId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Holiday ID already exists");
        }
        return holidayRepository.save(holiday);
    }

    public List<Holiday> getAllHolidays() {
        return holidayRepository.findAll();
    }

    public Holiday getHolidayById(String id) {
        return holidayRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Holiday not found"));
    }

    public void deleteHoliday(String id) {
        Holiday holiday = getHolidayById(id);
        holidayRepository.delete(holiday);
    }
}