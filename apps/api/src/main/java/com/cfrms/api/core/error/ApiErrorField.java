package com.cfrms.api.core.error;

/**
 * Field-level validation error. {@code message} is Vietnamese text written by the server.
 */
public record ApiErrorField(String field, String message) {
}
