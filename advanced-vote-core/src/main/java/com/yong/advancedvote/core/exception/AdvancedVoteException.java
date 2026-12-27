package com.yong.advancedvote.core.exception;

import lombok.Getter;
import org.jspecify.annotations.Nullable;

@Getter
public abstract class AdvancedVoteException extends RuntimeException {
    private final ErrorCode errorCode;
    private final String userMessage;
    private final LogLevel logLevel;
    private final String logMessage;

    protected AdvancedVoteException(ErrorCode errorCode, @Nullable String userMessage, LogLevel logLevel, String logMessage) {
        this(errorCode, userMessage, logLevel, logMessage, null);
    }

    protected AdvancedVoteException(ErrorCode errorCode, @Nullable String userMessage, LogLevel logLevel, String logMessage, @Nullable Throwable cause) {
        super(logMessage, cause);
        this.errorCode = errorCode;
        this.userMessage = userMessage == null ? "에러가 발생했습니다." : userMessage;
        this.logLevel = logLevel;
        this.logMessage = logMessage;
    }
}
