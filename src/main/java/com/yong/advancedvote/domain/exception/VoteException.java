package com.yong.advancedvote.domain.exception;

import java.util.Objects;
import org.jspecify.annotations.Nullable;
import org.slf4j.event.Level;

public abstract class VoteException extends RuntimeException {

    private static final ErrorCode DEFAULT_ERROR_CODE = new ErrorCode("ERROR");

    private final ErrorCode errorCode;
    private final String userMessage;
    private final Level logLevel;

    protected VoteException(String logMessage, String userMessage, Level logLevel) {
        this(DEFAULT_ERROR_CODE, logMessage, userMessage, logLevel, null);
    }

    protected VoteException(String logMessage, Level logLevel, @Nullable Throwable cause) {
        this(DEFAULT_ERROR_CODE, logMessage, logLevel, cause);
    }

    protected VoteException(String logMessage, String userMessage, Level logLevel, @Nullable Throwable cause) {
        this(DEFAULT_ERROR_CODE, logMessage, userMessage, logLevel, cause);
    }

    protected VoteException(ErrorCode errorCode, String logMessage, String userMessage, Level logLevel) {
        this(errorCode, logMessage, userMessage, logLevel, null);
    }

    protected VoteException(ErrorCode errorCode, String logMessage, Level logLevel, @Nullable Throwable cause) {
        this(errorCode, logMessage, "에러가 발생했습니다.", logLevel, cause);
    }

    protected VoteException(
            ErrorCode errorCode, String logMessage, String userMessage, Level logLevel, @Nullable Throwable cause) {
        super(Objects.requireNonNull(logMessage, "logMessage"), cause);
        this.errorCode = Objects.requireNonNull(errorCode, "errorCode");
        this.userMessage = Objects.requireNonNull(userMessage, "userMessage");
        this.logLevel = Objects.requireNonNull(logLevel, "logLevel");
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getUserMessage() {
        return userMessage;
    }

    public String getLogMessage() {
        return getMessage();
    }

    public Level getLogLevel() {
        return logLevel;
    }
}
