package com.example.gbpssync.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Locale;

public enum ActionType {
    INSERT,
    UPDATE,
    DELETE;

    @JsonCreator
    public static ActionType fromValue(String value) {
        return ActionType.valueOf(value.toUpperCase(Locale.ROOT));
    }
}
