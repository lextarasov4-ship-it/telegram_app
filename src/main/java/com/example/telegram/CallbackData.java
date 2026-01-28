package com.example.telegram;

import java.util.Optional;

public enum CallbackData {
    TARIFF("TARIFF"),
    CONFIRM("CONFIRM"),
    CANCEL("CANCEL"),
    TAKE_REQUEST("TAKE");

    private final String code;

    CallbackData(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public String withPayload(String payload) {
        return code + ":" + payload;
    }

    public static Optional<ParsedCallback> parse(String data) {
        if (data == null || data.isBlank()) {
            return Optional.empty();
        }
        for (CallbackData type : values()) {
            if (data.equals(type.code)) {
                return Optional.of(new ParsedCallback(type, null));
            }
            if (data.startsWith(type.code + ":")) {
                String payload = data.substring(type.code.length() + 1);
                return Optional.of(new ParsedCallback(type, payload));
            }
        }
        return Optional.empty();
    }

    public record ParsedCallback(CallbackData type, String payload) {
    }
}
