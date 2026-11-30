package com.aircall.dashboard.exception;

public class CallNotFoundException extends RuntimeException {
    public CallNotFoundException() {
        super("Call not found");
    }
}