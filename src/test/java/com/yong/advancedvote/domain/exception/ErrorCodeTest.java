package com.yong.advancedvote.domain.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ErrorCodeTest {

    @Test
    void 값이_같으면_같은_코드다() {
        assertThat(new ErrorCode("NOT_FOUND")).isEqualTo(new ErrorCode("NOT_FOUND"));
    }
}
