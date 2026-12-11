
package com.horizonhr.config;

import com.horizonhr.repository.AttendanceRepository;
import com.horizonhr.repository.EmployeeRepository;
import com.horizonhr.repository.HolidayRepository;
import com.horizonhr.repository.LeaveRequestRepository;

import com.horizonhr.service.AttendanceReportService;
import com.horizonhr.service.HolidayService;
import com.horizonhr.service.LeaveService;
import com.horizonhr.service.NotificationService;

import com.horizonhr.strategy.LeaveDayCalculator;
import com.horizonhr.strategy.WeekdayLeaveDayCalculator;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    public HolidayRepository holidayRepository() {
        return new HolidayRepository();
    }

    @Bean
    public LeaveDayCalculator leaveDayCalculator() {
        return new WeekdayLeaveDayCalculator();
    }

    @Bean(destroyMethod = "shutdown")
    public ExecutorService notificationExecutor() {
        return Executors.newFixedThreadPool(3);
    }

    @Bean
    public NotificationService notificationService(
            ExecutorService notificationExecutor) {
        return new NotificationService(notificationExecutor);
    }

    @Bean
    public HolidayService holidayService(HolidayRepository repository) {
        return new HolidayService(repository);
    }

    @Bean
    public AttendanceReportService attendanceReportService(
            AttendanceRepository repository) {
        return new AttendanceReportService(repository);
    }

    @Bean
    public LeaveService leaveService(
            EmployeeRepository employees,
            LeaveRequestRepository requests,
            LeaveDayCalculator calculator) {
        return new LeaveService(employees, requests, calculator);
    }
}
