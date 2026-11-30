package com.pedrohenrique.template.exceptions;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.pedrohenrique.template.exceptions.custom.EmailAlreadyExistsException;
import com.pedrohenrique.template.exceptions.custom.InvalidRefreshTokenException;
import com.pedrohenrique.template.exceptions.custom.UsernameAlreadyExistsException;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;

/**
 * Extends ResponseEntityExceptionHandler so that Spring MVC exceptions
 * (405, 415, 404, missing params, etc.) keep their correct status codes
 * instead of falling into the generic 500 handler.
 *
 * NOTE: exceptions thrown inside servlet filters (e.g. a JWT filter) never
 * reach this class. Configure an AuthenticationEntryPoint and an
 * AccessDeniedHandler in your SecurityFilterChain for those cases.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ---------- Spring MVC overrides ----------

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        Map<String, List<String>> invalidFields = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> invalidFields
                .computeIfAbsent(error.getField(), key -> new ArrayList<>())
                .add(error.getDefaultMessage()));

        List<String> globalErrors = ex.getBindingResult().getGlobalErrors().stream()
                .map(ObjectError::getDefaultMessage)
                .toList();

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Validation failed for one or more fields.");
        problem.setTitle("Validation error");
        problem.setProperty("invalid_fields", invalidFields);
        if (!globalErrors.isEmpty()) {
            problem.setProperty("global_errors", globalErrors);
        }

        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        // Log the real cause, but never expose Jackson internals to the client.
        log.debug("Unreadable request body", ex);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Malformed JSON request or invalid data format.");
        problem.setTitle("Invalid request body");

        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    // ---------- Authentication / authorization ----------

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(BadCredentialsException ex) {
        // Same generic message for "user not found" and "wrong password"
        // to avoid user enumeration.
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED, "The username or password is incorrect.");
        problem.setTitle("Authentication failed");
        return problem;
    }

    @ExceptionHandler(IllegalArgumentException.class)
     public ProblemDetail handleIllegalArgumentException(BadCredentialsException ex) {
        // Same generic message for "user not found" and "wrong password"
        // to avoid user enumeration.
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED, "The username or password is incorrect.");
        problem.setTitle("Authentication failed");
        return problem;
    }

    @ExceptionHandler(AccountStatusException.class)
    public ProblemDetail handleAccountStatus(AccountStatusException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN, "The account is locked, disabled or expired.");
        problem.setTitle("Account unavailable");
        return problem;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN, "You are not authorized to access this resource.");
        problem.setTitle("Access denied");
        return problem;
    }

    @ExceptionHandler(ExpiredJwtException.class)
    public ProblemDetail handleExpiredJwt(ExpiredJwtException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED, "The JWT token has expired.");
        problem.setTitle("Token expired");
        return problem;
    }
    @ExceptionHandler(InternalAuthenticationServiceException.class)
    public ProblemDetail handleInexistantUser(InternalAuthenticationServiceException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED, "Username or password invalid.");
        problem.setTitle("Invalid credentials");
        return problem;
    }

    @ExceptionHandler(JwtException.class)
    public ProblemDetail handleInvalidJwt(JwtException ex) {
        log.debug("Invalid JWT", ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED, "The JWT token is invalid.");
        problem.setTitle("Invalid token");
        return problem;
    }

    // ---------- Domain ----------

    @ExceptionHandler({ EmailAlreadyExistsException.class, UsernameAlreadyExistsException.class })
    public ProblemDetail handleConflict(RuntimeException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Resource already exists");
        return problem;
    }

    @ExceptionHandler({ InvalidRefreshTokenException.class })
    public ProblemDetail handleInvalidToken(RuntimeException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
        problem.setTitle("Token is invalid");
        return problem;
    }

    // ---------- Fallback ----------

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
        problem.setTitle("Internal server error");
        return problem;
    }
}