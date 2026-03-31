package com.vehiclemanagement.workshop.exceptions;




import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.http.HttpStatus;

@Data
@EqualsAndHashCode(callSuper = true)
public class WorkshopException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public WorkshopException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }
}