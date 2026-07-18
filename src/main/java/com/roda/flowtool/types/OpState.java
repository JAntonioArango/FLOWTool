package com.roda.flowtool.types;

import lombok.Getter;

@Getter
public enum OpState {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private final String displayName;

    OpState(String displayName) {
        this.displayName = displayName;
    }
}
