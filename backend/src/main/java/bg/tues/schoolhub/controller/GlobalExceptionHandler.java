package bg.tues.schoolhub.controller;

import bg.tues.schoolhub.controller.dto.ErrorResponse;
import bg.tues.schoolhub.exception.InvalidDataException;
import bg.tues.schoolhub.exception.LessonConflictException;
import bg.tues.schoolhub.exception.ResourceNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Превръща грешките в разбираем отговор за браузъра. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidDataException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidData(InvalidDataException error) {
        return new ErrorResponse(error.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleUnreadableRequest() {
        return new ErrorResponse("Изпратените данни са непълни или в грешен формат.");
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(ResourceNotFoundException error) {
        return new ErrorResponse(error.getMessage());
    }

    @ExceptionHandler(LessonConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleLessonConflict(LessonConflictException error) {
        return new ErrorResponse(error.getMessage());
    }

    @ExceptionHandler(DuplicateKeyException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleDuplicate() {
        return new ErrorResponse("Вече има запис с това име.");
    }

    /** Базата пази данните и сама, например не дава да се изтрие клас с ученици. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleDatabaseRule() {
        return new ErrorResponse("Действието не е възможно, защото записът е свързан с други данни.");
    }
}
