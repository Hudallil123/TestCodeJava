package com.example.TestCode.exception;

public class SftpConnectionException extends RuntimeException {

    public SftpConnectionException(String message) {
        super(message);
    }

    public SftpConnectionException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}
