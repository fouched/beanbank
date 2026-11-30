package com.apex.beanbank.security.internal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice(assignableTypes = AuthController.class)
class SecurityExceptionHandler {


    @ExceptionHandler(BadCredentialsException.class)
    ProblemDetail handleBadCredentials(BadCredentialsException ex) {
        // Always return a generic message so attackers cannot enumerate valid emails
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password."
        );
        problem.setTitle("Authentication Failed");
        problem.setType(URI.create("https://beanbank.apex"));
        return problem;
    }

    @ExceptionHandler({LockedException.class, DisabledException.class})
    ProblemDetail handleAccountRestricted(RuntimeException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN,
                "This account is locked or disabled. Please contact support."
        );
        problem.setTitle("Account Restricted");
        problem.setType(URI.create("https://beanbank.apex"));
        return problem;
    }

}
