package com.github.chainoftrustlab.attestor.core.config;

public record Secret(String value) {
    private static final String REDACTED = "***";

    @Override
    public String toString() {
        return REDACTED;
    }
}
