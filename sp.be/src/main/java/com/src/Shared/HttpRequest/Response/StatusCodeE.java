package com.src.Shared.HttpRequest.Response;

public enum StatusCodeE {
    SUCCESS(1),
    ERROR(0);

    private final int value;

    StatusCodeE(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
