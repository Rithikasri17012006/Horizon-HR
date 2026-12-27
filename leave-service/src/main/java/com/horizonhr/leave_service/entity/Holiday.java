package com.horizonhr.leave_service.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "leave_holiday")
public class Holiday {

    @Id
    private String holidayId;

    private String holidayName;

    private LocalDate holidayDate;

    private String description;

    public Holiday() {
    }

    public Holiday(String holidayId, String holidayName,
                   LocalDate holidayDate, String description) {
        this.holidayId = holidayId;
        this.holidayName = holidayName;
        this.holidayDate = holidayDate;
        this.description = description;
    }

    public String getHolidayId() {
        return holidayId;
    }

    public String getHolidayName() {
        return holidayName;
    }

    public LocalDate getHolidayDate() {
        return holidayDate;
    }

    public String getDescription() {
        return description;
    }
}