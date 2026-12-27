package com.yong.advancedvoteapi.controller;

import com.yong.advancedvote.core.exception.AdvancedVoteClientException;
import com.yong.advancedvote.core.exception.AdvancedVoteException;
import com.yong.advancedvote.core.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler
    ResponseEntity<ErrorResponse> handle(AdvancedVoteException exception) {
        switch (exception.getLogLevel()) {
            case WARN -> log.warn(exception.getLogMessage(), exception);
            case ERROR -> log.error(exception.getLogMessage(), exception);
        }
        HttpStatus status = exception instanceof AdvancedVoteClientException ? HttpStatus.BAD_REQUEST : HttpStatus.INTERNAL_SERVER_ERROR;
        return ResponseEntity.status(status).body(ErrorResponse.of(exception.getErrorCode(), exception.getUserMessage()));
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    ErrorResponse handle(Exception exception) {
        log.error(exception.getMessage(), exception);
        return ErrorResponse.of(ErrorCode.DEFAULT, "에러가 발생했습니다.");
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception exception, @Nullable Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        log.error(exception.getMessage(), exception);
        ErrorResponse response = ErrorResponse.of(ErrorCode.DEFAULT, "에러가 발생했습니다.");
        return ResponseEntity.status(status).headers(headers).body(response);
    }
}
