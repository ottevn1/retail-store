package ru.university.retailstore.exception;

import java.time.LocalDateTime;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import ru.university.retailstore.dto.ErrorDetails;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorDetails> handleApi(ApiException e) {
        return ResponseEntity.status(e.getStatus()).contentType(org.springframework.http.MediaType.APPLICATION_JSON).body(
                new ErrorDetails(LocalDateTime.now(), e.getStatus().value(), e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDetails> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().get(0).getField() + ": неверное значение";
        return ResponseEntity.badRequest().contentType(org.springframework.http.MediaType.APPLICATION_JSON).body(new ErrorDetails(LocalDateTime.now(), 400, message));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorDetails> handleRequest(Exception e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ErrorDetails(LocalDateTime.now(), 400, "Неверный запрос"));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorDetails> handleIntegrity(DataIntegrityViolationException e) {
        return ResponseEntity.status(409).contentType(org.springframework.http.MediaType.APPLICATION_JSON).body(new ErrorDetails(LocalDateTime.now(), 409,
                "Запись уже существует или используется связанными данными"));
    }
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorDetails> handleDenied(AccessDeniedException e) {
        return ResponseEntity.status(403).contentType(org.springframework.http.MediaType.APPLICATION_JSON).body(new ErrorDetails(LocalDateTime.now(), 403, "Недостаточно прав для выполнения операции"));
    }
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorDetails> handleSize(MaxUploadSizeExceededException e) {
        return ResponseEntity.status(413).contentType(org.springframework.http.MediaType.APPLICATION_JSON).body(new ErrorDetails(LocalDateTime.now(), 413, "Файл превышает допустимый размер 5 МБ"));
    }
    @ExceptionHandler({MissingServletRequestPartException.class, HandlerMethodValidationException.class, ConstraintViolationException.class})
    public ResponseEntity<ErrorDetails> handleInvalid(Exception e) {
        return ResponseEntity.badRequest().contentType(org.springframework.http.MediaType.APPLICATION_JSON).body(new ErrorDetails(LocalDateTime.now(), 400, "Проверьте обязательные поля и параметры запроса"));
    }
}
