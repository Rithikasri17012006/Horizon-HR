
package com.horizonhr.model;

public enum LeaveStatus {

    PENDING,
    APPROVED,
    REJECTED;

    public String getDescription() {
        return switch (this) {
            case PENDING -> "Leave request is awaiting approval";
            case APPROVED -> "Leave request has been approved";
            case REJECTED -> "Leave request has been rejected";
        };
    }
}
