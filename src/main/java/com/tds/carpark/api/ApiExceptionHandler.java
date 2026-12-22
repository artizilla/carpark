package com.tds.carpark.api;

import java.util.stream.Collectors;

import com.tds.carpark.exception.CarParkFullException;
import com.tds.carpark.exception.InvalidVehicleTypeException;
import com.tds.carpark.exception.VehicleAlreadyParkedException;
import com.tds.carpark.exception.VehicleNotFoundException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(InvalidVehicleTypeException.class)
    public ProblemDetail handleInvalidVehicleType(final InvalidVehicleTypeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(VehicleNotFoundException.class)
    public ProblemDetail handleVehicleNotFound(final VehicleNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler({VehicleAlreadyParkedException.class, CarParkFullException.class})
    public ProblemDetail handleConflict(final RuntimeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            final MethodArgumentNotValidException exception, final HttpHeaders headers,
            final HttpStatusCode status, final WebRequest request) {
        final var detail = exception.getBindingResult().getFieldErrors().stream()
            .map(this::describe)
            .sorted()
            .collect(Collectors.joining("; "));
        final var problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        return handleExceptionInternal(exception, problemDetail, headers, status, request);
    }

    private String describe(final FieldError fieldError) {
        return fieldError.getField() + " " + fieldError.getDefaultMessage();
    }
}
