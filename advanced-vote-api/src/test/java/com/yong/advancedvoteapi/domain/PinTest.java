package com.yong.advancedvoteapi.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class PinTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"123", "12345", "12a4", " 123", "１２３４"})
    void 숫자_4자리가_아니면_만들_수_없다(String plainPin) {
        assertThatExceptionOfType(InvalidPinException.class).isThrownBy(() -> Pin.fromPlain(plainPin));
    }

    @Test
    void 잘못_입력한_PIN은_로그_메시지에만_남긴다() {
        InvalidPinException exception = new InvalidPinException("0123 ");

        assertThat(exception.getLogMessage()).isEqualTo("PIN은 숫자 4자리여야 합니다. (입력값: [0123 ])");
        assertThat(exception.getUserMessage()).isEqualTo("PIN은 숫자 4자리여야 합니다.");
    }

    @Test
    void 입력한_PIN이_일치하는지_확인한다() {
        Pin pin = Pin.fromPlain("0123");

        assertThat(pin.matches("0123")).isTrue();
        assertThat(pin.matches("123")).isFalse();
        assertThat(pin.matches("9999")).isFalse();
        assertThat(pin.matches(null)).isFalse();
    }

    @Test
    void 원문_대신_해시를_저장한다() {
        Pin pin = Pin.fromPlain("0123");

        assertThat(pin).extracting("hash").asString().startsWith("$2");
    }
}
