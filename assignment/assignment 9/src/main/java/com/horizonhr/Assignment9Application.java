package com.horizonhr;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

import java.util.Arrays;

@SpringBootApplication
public class Assignment9Application {

    private static final Logger log = LoggerFactory.getLogger(Assignment9Application.class);

    private final Environment environment;

    public Assignment9Application(Environment environment) {
        this.environment = environment;
    }

    public static void main(String[] args) {
        log.info("Starting HorizonHR Assignment 9 (Logging & Monitoring) service...");
        SpringApplication.run(Assignment9Application.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void logStartupSummary() {
        String appName = environment.getProperty("spring.application.name", "horizonhr-assignment9");
        String port = environment.getProperty("server.port", "8080");
        String[] profiles = environment.getActiveProfiles();
        String profileLabel = profiles.length == 0 ? "default" : Arrays.toString(profiles);

        log.info("Application ready: name={}, port={}, profiles={}, javaVersion={}",
                appName, port, profileLabel, System.getProperty("java.version"));
    }
}
