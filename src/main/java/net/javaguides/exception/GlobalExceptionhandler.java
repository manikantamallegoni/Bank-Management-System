package net.javaguides.exception;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalExceptionhandler {
    // Handle specific Exception -AccountException
    @ExceptionHandler(AccountException.class)
    public ResponseEntity<Errordetails>handleAccountException(AccountException exception, WebRequest request) {
        Errordetails errordetails= new Errordetails(
              LocalDateTime.now(),
                exception.getClass().getSimpleName(),
                request.getDescription(false),
                "ACCOUNT_NOT_FOUND"


        );
        return new  ResponseEntity<>(errordetails, HttpStatus.NOT_FOUND);
        
    }
    //handle Generic Exception
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Errordetails>handleAccountException(Exception exception, WebRequest WebRequest) {
        Errordetails errordetails= new Errordetails(
             LocalDateTime.now(),
             exception.getMessage(),
                WebRequest.getDescription(false),
                "INTERNAL_SERVER_ERROR"
        );
        return new  ResponseEntity<>(errordetails, HttpStatus.INTERNAL_SERVER_ERROR);

    }
}
