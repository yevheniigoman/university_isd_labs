package com.runningtracker.web;

import com.runningtracker.auth.exception.InvalidCredentialsException;
import com.runningtracker.dto.ErrorResponse;
import com.runningtracker.goal.GoalNotFoundException;
import com.runningtracker.training.TrainingNotFoundException;
import com.runningtracker.validation.GoalValidationException;
import com.runningtracker.validation.TrainingValidationException;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates request-validation failures into the {@code Error} schema ({@code {"message": "..."}})
 * used by every documented error response.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse onValidationFailure(MethodArgumentNotValidException exception) {
        String message =
                exception.getBindingResult().getFieldErrors().stream()
                        .map(FieldError::getDefaultMessage)
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElse("Invalid request.");
        return new ErrorResponse(message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse onUnreadableBody(HttpMessageNotReadableException exception) {
        return new ErrorResponse("Malformed request.");
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse onInvalidCredentials(InvalidCredentialsException exception) {
        return new ErrorResponse("Invalid email or password");
    }

    @ExceptionHandler(TrainingValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse onTrainingValidationFailure(TrainingValidationException exception) {
        return new ErrorResponse(exception.getMessage());
    }

    @ExceptionHandler(TrainingNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse onTrainingNotFound(TrainingNotFoundException exception) {
        return new ErrorResponse(exception.getMessage());
    }

    @ExceptionHandler(GoalValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse onGoalValidationFailure(GoalValidationException exception) {
        return new ErrorResponse(exception.getMessage());
    }

    @ExceptionHandler(GoalNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse onGoalNotFound(GoalNotFoundException exception) {
        return new ErrorResponse(exception.getMessage());
    }
}
