package com.roda.flowtool.types;

import lombok.Getter;

@Getter
public enum OpPriority {
    S("S"),
    A("A"),
    B("B"),
    C("C");

    private final String displayName;
    OpPriority(String displayName) {
        this.displayName = displayName;
    }
}