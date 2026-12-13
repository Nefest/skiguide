package com.skiguide.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(
                    GlobalExceptionHandler.class
            );

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleNotFound(
            ResourceNotFoundException e
    ) {

        return error(
                HttpStatus.NOT_FOUND,
                "Запрашиваемый объект не найден"
        );
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ModelAndView handleBadRequest(Exception e) {

        return error(
                HttpStatus.BAD_REQUEST,
                "Переданы некорректные данные"
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDenied(
            AccessDeniedException e
    ) {

        return error(
                HttpStatus.FORBIDDEN,
                "Недостаточно прав для выполнения операции"
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ModelAndView handleDatabaseConflict(
            DataIntegrityViolationException e
    ) {

        log.warn("Нарушение ограничений базы данных");

        return error(
                HttpStatus.CONFLICT,
                "Операция нарушает ограничения базы данных"
        );
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleUnexpectedException(
            Exception e
    ) {

        log.error("Непредвиденная ошибка приложения", e);

        return error(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Произошла внутренняя ошибка системы"
        );
    }

    private ModelAndView error(
            HttpStatus status,
            String message
    ) {

        ModelAndView view =
                new ModelAndView("error/page");

        view.setStatus(status);

        view.addObject("code", status.value());
        view.addObject("message", message);

        return view;
    }
}