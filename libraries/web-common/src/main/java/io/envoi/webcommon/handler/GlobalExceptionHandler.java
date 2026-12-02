package io.envoi.webcommon.handler;

import io.envoi.webcommon.dto.response.ApiErrorResponse;
import io.envoi.webcommon.exception.ForbiddenOperationException;
import io.envoi.webcommon.exception.RatingDescriptionValidationException;
import io.envoi.webcommon.exception.RatingValueException;
import io.envoi.webcommon.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleResourceNotFoundException(ResourceNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiErrorResponse(
                    HttpStatus.NOT_FOUND.value(),
                        "NOT_FOUND",
                        e.getMessage()
                ));
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    public ResponseEntity<ApiErrorResponse> handleForbiddenOperationException(ForbiddenOperationException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiErrorResponse(
                        HttpStatus.FORBIDDEN.value(),
                        "FORBIDDEN",
                        e.getMessage()
                ));
    }

    @ExceptionHandler(RatingValueException.class)
    public ResponseEntity<ApiErrorResponse> handleRatingValueException(RatingValueException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse(
                        HttpStatus.BAD_REQUEST.value(),
                        "BAD_REQUEST",
                        e.getMessage()
                ));
    }

    @ExceptionHandler(RatingDescriptionValidationException.class)
    public ResponseEntity<ApiErrorResponse> handleRatingDescriptionValidationException(RatingDescriptionValidationException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse(
                        HttpStatus.BAD_REQUEST.value(),
                        "BAD_REQUEST",
                        e.getMessage()
                ));
    }

}
