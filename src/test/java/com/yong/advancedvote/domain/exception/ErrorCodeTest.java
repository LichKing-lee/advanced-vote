package com.yong.advancedvote.domain.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class ErrorCodeTest {

    @ParameterizedTest
    @ValueSource(strings = {"NOT_FOUND", "INVALID_INPUT", "FORBIDDEN", "ERROR_2"})
    void UPPER_SNAKE_CASE는_허용한다(String value) {
        assertThat(new ErrorCode(value).value()).isEqualTo(value);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "not_found", "NotFound", "NOT-FOUND", "_NOT_FOUND", "NOT_FOUND_", "NOT__FOUND", "2_NOT_FOUND"})
    void UPPER_SNAKE_CASE가_아니면_거절한다(String value) {
        assertThatThrownBy(() -> new ErrorCode(value))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 값이_같으면_같은_코드다() {
        assertThat(new ErrorCode("NOT_FOUND")).isEqualTo(new ErrorCode("NOT_FOUND"));
    }
}
