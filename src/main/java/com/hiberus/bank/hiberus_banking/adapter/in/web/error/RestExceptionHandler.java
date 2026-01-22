package com.hiberus.bank.hiberus_banking.adapter.in.web.error;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.reactive.resource.NoResourceFoundException;

import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.ProblemDetails;
import com.hiberus.bank.hiberus_banking.domain.error.NotFoundException;
import com.hiberus.bank.hiberus_banking.domain.error.ValidationException;

@RestControllerAdvice
public class RestExceptionHandler {

  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<ProblemDetails> handleNotFound(NotFoundException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
        .body(problem(
            "https://hiberus.bank.com/problems/not-found",
            "Not found",
            404,
            ex.getMessage()));
  }

  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<ProblemDetails> handleValidation(ValidationException ex) {
    return ResponseEntity.badRequest()
        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
        .body(problem(
            "https://hiberus.bank.com/problems/validation-error",
            "Validation error",
            400,
            ex.getMessage()));
  }

  @ExceptionHandler(WebExchangeBindException.class)
  public ResponseEntity<ProblemDetails> handleWebExchangeBindException(WebExchangeBindException ex) {
    // Simplify the message or extract field errors
    return ResponseEntity.badRequest()
        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
        .body(problem(
            "https://hiberus.bank.com/problems/validation-error",
            "Validation error",
            400,
            "Validation failed for one or more arguments: " + ex.getMessage()));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ProblemDetails> handleGeneric(Exception ex) {
    ex.printStackTrace();
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
        .body(problem(
            "https://hiberus.bank.com/problems/internal-error",
            "Internal Server Error",
            500,
            "Unexpected error: " + ex.getClass().getName() + " - " + ex.getMessage()));
  }

  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<ProblemDetails> handleNoResource(NoResourceFoundException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem(
        "https://hiberus.bank.com/problems/not-found",
        "Not found",
        404,
        ex.getMessage()));
  }

  private static ProblemDetails problem(String type, String title, int status, String detail) {
    var pd = new ProblemDetails();
    pd.setType(type);
    pd.setTitle(title);
    pd.setStatus(status);
    pd.setDetail(detail);
    return pd;
  }
}
