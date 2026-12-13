package com.yong.advancedvote.domain.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.slf4j.event.Level;

class VoteExceptionTest {

    private static final ErrorCode CODE = new ErrorCode("TEST_ERROR");

    @Test
    void 사용자_메시지와_로그_메시지를_따로_갖는다() {
        VoteException e = new TestException(CODE, "log", "user", Level.INFO);

        assertThat(e.getErrorCode()).isEqualTo(CODE);
        assertThat(e.getLogMessage()).isEqualTo("log");
        assertThat(e.getUserMessage()).isEqualTo("user");
        assertThat(e.getLogLevel()).isEqualTo(Level.INFO);
        assertThat(e.getCause()).isNull();
    }

    @Test
    void 로그_메시지가_getMessage로_나온다() {
        VoteException e = new TestException(CODE, "log", "user", Level.INFO);

        assertThat(e.getMessage()).isEqualTo("log");
    }

    @Test
    void cause를_유지한다() {
        RuntimeException cause = new RuntimeException("db down");

        VoteException e = new TestException(CODE, "log", "user", Level.ERROR, cause);

        assertThat(e.getCause()).isSameAs(cause);
        assertThat(e.getLogMessage()).isEqualTo("log");
        assertThat(e.getUserMessage()).isEqualTo("user");
    }

    @Test
    void 사용자_메시지_없이_만들면_로그_메시지_대신_기본_문구를_보여준다() {
        RuntimeException cause = new RuntimeException("db down");

        VoteException e = new TestException(CODE, "log", Level.ERROR, cause);

        assertThat(e.getUserMessage()).isEqualTo("에러가 발생했습니다.");
        assertThat(e.getLogMessage()).isEqualTo("log");
        assertThat(e.getCause()).isSameAs(cause);
    }

    @Test
    void 코드_없이_만들면_ERROR_코드다() {
        RuntimeException cause = new RuntimeException("db down");
        ErrorCode error = new ErrorCode("ERROR");

        assertThat(new TestException("log", "user", Level.INFO).getErrorCode()).isEqualTo(error);
        assertThat(new TestException("log", Level.ERROR, cause).getErrorCode()).isEqualTo(error);
        assertThat(new TestException("log", "user", Level.ERROR, cause).getErrorCode()).isEqualTo(error);
    }

    @Test
    void 코드_없이_만들어도_메시지가_제자리에_들어간다() {
        RuntimeException cause = new RuntimeException("db down");

        VoteException withUserMessage = new TestException("log", "user", Level.ERROR, cause);
        VoteException withoutUserMessage = new TestException("log", Level.ERROR, cause);

        assertThat(withUserMessage.getLogMessage()).isEqualTo("log");
        assertThat(withUserMessage.getUserMessage()).isEqualTo("user");
        assertThat(withUserMessage.getCause()).isSameAs(cause);
        assertThat(withoutUserMessage.getLogMessage()).isEqualTo("log");
        assertThat(withoutUserMessage.getUserMessage()).isEqualTo("에러가 발생했습니다.");
        assertThat(withoutUserMessage.getCause()).isSameAs(cause);
    }

    @Test
    void cause를_뺀_값은_null일_수_없다() {
        assertThatThrownBy(() -> new TestException(null, "log", "user", Level.INFO))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new TestException(CODE, null, "user", Level.INFO))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new TestException(CODE, "log", null, Level.INFO))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new TestException(CODE, "log", "user", null))
                .isInstanceOf(NullPointerException.class);
    }

    private static class TestException extends VoteException {

        TestException(String logMessage, String userMessage, Level logLevel) {
            super(logMessage, userMessage, logLevel);
        }

        TestException(String logMessage, Level logLevel, @Nullable Throwable cause) {
            super(logMessage, logLevel, cause);
        }

        TestException(String logMessage, String userMessage, Level logLevel, @Nullable Throwable cause) {
            super(logMessage, userMessage, logLevel, cause);
        }

        TestException(ErrorCode errorCode, String logMessage, String userMessage, Level logLevel) {
            super(errorCode, logMessage, userMessage, logLevel);
        }

        TestException(ErrorCode errorCode, String logMessage, Level logLevel, @Nullable Throwable cause) {
            super(errorCode, logMessage, logLevel, cause);
        }

        TestException(
                ErrorCode errorCode, String logMessage, String userMessage, Level logLevel, @Nullable Throwable cause) {
            super(errorCode, logMessage, userMessage, logLevel, cause);
        }
    }
}
