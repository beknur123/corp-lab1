package handler;

import client.DownstreamClient.DownstreamRejectedException;
import client.DownstreamClient.DownstreamUnavailableException;
import domain.DuplicateTicket;
import domain.TicketNotFound;
import dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private String resolveCorrelationId(HttpServletRequest request) {
        Object attr = request.getAttribute("correlationId");
        if (attr instanceof String s && !s.isBlank()) {
            return s;
        }
        String mdc = MDC.get("correlationId");
        if (mdc != null && !mdc.isBlank()) {
            return mdc;
        }
        String header = request.getHeader("X-Correlation-Id");
        if (header != null && !header.isBlank()) {
            return header.trim();
        }
        return UUID.randomUUID().toString();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        FieldError fieldError = ex.getBindingResult().getFieldError();
        String message = fieldError != null
                ? fieldError.getField() + ": " + fieldError.getDefaultMessage()
                : "validation error";
        ErrorResponse error = new ErrorResponse("VALIDATION", message, resolveCorrelationId(request));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse("VALIDATION", "id must be a UUID", resolveCorrelationId(request));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse("VALIDATION", "body must be JSON", resolveCorrelationId(request));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaType(HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse("UNSUPPORTED", "unsupported media type", resolveCorrelationId(request));
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(error);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse("NOT_FOUND", "resource not found", resolveCorrelationId(request));
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(TicketNotFound.class)
    public ResponseEntity<ErrorResponse> handleNotFound(TicketNotFound ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse("NOT_FOUND", ex.getMessage(), resolveCorrelationId(request));
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(DuplicateTicket.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateTicket ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse("DUPLICATE", ex.getMessage(), resolveCorrelationId(request));
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(DownstreamRejectedException.class)
    public ResponseEntity<ErrorResponse> handleDownstreamRejected(DownstreamRejectedException ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse("DOWNSTREAM_REJECTED", ex.getMessage(), resolveCorrelationId(request));
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(error);
    }

    @ExceptionHandler(DownstreamUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleDownstreamUnavailable(DownstreamUnavailableException ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse("DOWNSTREAM", ex.getMessage(), resolveCorrelationId(request));
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse("INTERNAL", "unexpected error", resolveCorrelationId(request));
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}