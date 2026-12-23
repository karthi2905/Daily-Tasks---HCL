package com.technova.booksrel.exception;

import jakarta.persistence.OptimisticLockException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "Resource Not Found", "not-found", ex.getMessage(), request);
    }

    @ExceptionHandler(OutOfCopiesException.class)
    public ProblemDetail handleOutOfCopies(OutOfCopiesException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, "Out of Copies", "out-of-copies", ex.getMessage(), request);
    }

    @ExceptionHandler(BorrowProcessingException.class)
    public ProblemDetail handleBorrowFailure(BorrowProcessingException ex, HttpServletRequest request) {
        return build(HttpStatus.UNPROCESSABLE_ENTITY, "Borrow Rolled Back", "borrow-rolled-back", ex.getMessage(), request);
    }

    @ExceptionHandler({ObjectOptimisticLockingFailureException.class, OptimisticLockException.class})
    public ProblemDetail handleOptimisticLock(Exception ex, HttpServletRequest request) {
        return build(
                HttpStatus.CONFLICT,
                "Optimistic Lock Conflict",
                "optimistic-lock-conflict",
                "Stale @Version detected: the book was modified concurrently by another transaction",
                request
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        ProblemDetail pd = build(HttpStatus.BAD_REQUEST, "Validation Failed", "validation", "Invalid request body", request);
        List<Map<String, Object>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> Map.<String, Object>of(
                        "field", fe.getField(),
                        "message", String.valueOf(fe.getDefaultMessage())
                ))
                .toList();
        pd.setProperty("errors", errors);
        return pd;
    }

    private ProblemDetail build(HttpStatus status, String title, String slug, String detail, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setType(URI.create("https://api.technova.com/errors/" + slug));
        pd.setTitle(title);
        pd.setInstance(URI.create(req.getRequestURI()));
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }
}
