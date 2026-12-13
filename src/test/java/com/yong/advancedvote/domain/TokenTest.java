package com.yong.advancedvote.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Base64;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class TokenTest {

    @Test
    void 생성한_토큰은_32바이트_base64url이다() {
        String value = Token.generate().value();

        assertThat(value).hasSize(43).matches("[A-Za-z0-9_-]+");
        assertThat(Base64.getUrlDecoder().decode(value)).hasSize(32);
    }

    @Test
    void 생성할_때마다_다른_토큰이다() {
        Set<Token> tokens = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            tokens.add(Token.generate());
        }

        assertThat(tokens).hasSize(1000);
    }

    @Test
    void 해시는_SHA_256_소문자_hex다() {
        assertThat(new Token("abc").hash())
                .isEqualTo(new TokenHash("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"));
    }

    @Test
    void 같은_토큰은_같은_해시다() {
        Token token = Token.generate();

        assertThat(new Token(token.value()).hash()).isEqualTo(token.hash());
        assertThat(Token.generate().hash()).isNotEqualTo(token.hash());
    }

    @Test
    void toString은_값을_가린다() {
        Token token = Token.generate();

        assertThat(token.toString()).isEqualTo("Token[****]").doesNotContain(token.value());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void 비어_있으면_거부한다(String value) {
        assertThatThrownBy(() -> new Token(value)).isInstanceOf(IllegalArgumentException.class);
    }
}
