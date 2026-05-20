package com.electronics.store.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView handleNotFound(NoHandlerFoundException ex) {
        log.error("404 Not Found: {}", ex.getRequestURL());
        return buildErrorView(HttpStatus.NOT_FOUND.value(), "Запрашиваемая страница не найдена");
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ModelAndView handleAccessDenied(AccessDeniedException ex) {
        log.error("403 Forbidden: {}", ex.getMessage());
        return buildErrorView(HttpStatus.FORBIDDEN.value(), "У вас нет прав для доступа к этой странице");
    }

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView handleEntityNotFound(EntityNotFoundException ex) {
        log.error("Entity not found: {}", ex.getMessage());
        return buildErrorView(HttpStatus.NOT_FOUND.value(), "Запрашиваемая запись не найдена: " + ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ModelAndView handleValidationExceptions(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult().getAllErrors().stream()
                .map(error -> {
                    if (error instanceof FieldError) {
                        return ((FieldError) error).getField() + ": " + error.getDefaultMessage();
                    }
                    return error.getDefaultMessage();
                })
                .collect(Collectors.joining("; "));
        log.error("Validation error: {}", errors);
        return buildErrorView(HttpStatus.BAD_REQUEST.value(), "Ошибка валидации: " + errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ModelAndView handleConstraintViolation(ConstraintViolationException ex) {
        String errors = ex.getConstraintViolations().stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .collect(Collectors.joining("; "));
        log.error("Constraint violation: {}", errors);
        return buildErrorView(HttpStatus.BAD_REQUEST.value(), "Некорректные данные: " + errors);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ModelAndView handleGenericException(Exception ex) {
        log.error("Unexpected error: ", ex);
        return buildErrorView(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Что-то пошло не так... Мы уже работаем над исправлением.");
    }

    private ModelAndView buildErrorView(int statusCode, String message) {
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("statusCode", statusCode);
        mav.addObject("errorMessage", message);
        mav.addObject("timestamp", LocalDateTime.now());
        return mav;
    }
}