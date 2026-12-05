
package com.horizonhr.model;

public enum AttendanceStatus {

    PRESENT,
    WEEKEND;

    public String getDescription() {
        return switch (this) {
            case PRESENT -> "Employee was present";
            case WEEKEND -> "Non-working weekend day";
        };
    }
}
