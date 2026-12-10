package com.radwanalbunni.automation.api;

/** Preserves HTTP 503 as an availability failure, including non-JSON replies. */
public final class ServiceUnavailableException extends IllegalStateException {
    public ServiceUnavailableException() {
        super("API service unavailable (HTTP 503)");
    }
}
