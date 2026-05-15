package net.javaguides.exception;

import java.time.LocalDateTime;

public record Errordetails(LocalDateTime timestamp
        , String message,
        String details
        ,String errorCode) {
}
