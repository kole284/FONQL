package com.fonql.backend.query;

public class OracleQueryException extends RuntimeException {
    public OracleQueryException(String message, Throwable cause) {
        super(message, cause);
    }
}
