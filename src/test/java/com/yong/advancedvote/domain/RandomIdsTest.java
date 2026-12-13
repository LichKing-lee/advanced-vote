package com.yong.advancedvote.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yong.advancedvote.domain.exception.ErrorCode;
import com.yong.advancedvote.domain.exception.InvalidIdException;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

/** {@link RandomIds}와 이를 쓰는 id 값 객체({@link PollId}, {@link ParticipantId})의 규칙 테스트. */
class RandomIdsTest {

    @Test
    void 생성한_id는_base62_10자이고_규칙을_통과한다() {
        String id = RandomIds.generate();

        assertThat(id).hasSize(10).matches("[0-9A-Za-z]+");
        assertThatNoException().isThrownBy(() -> RandomIds.requireValid(id, "Id"));
    }

    @Test
    void 생성할_때마다_다른_id다() {
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            ids.add(RandomIds.generate());
        }

        assertThat(ids).hasSize(1000);
    }

    @Test
    void 열_자보다_긴_base62도_허용한다() {
        assertThatNoException().isThrownBy(() -> RandomIds.requireValid("k3Jd9xPq2aZ", "Id"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "k3Jd9xPq2", "k3Jd9xPq-a", "k3Jd9xPq2_", "가나다라마바사아자차"})
    void 규칙에_맞지_않으면_거부한다(String value) {
        assertThatThrownBy(() -> RandomIds.requireValid(value, "Id"))
                .isInstanceOf(InvalidIdException.class)
                .extracting("errorCode", "userMessage")
                .containsExactly(new ErrorCode("INVALID_ID"), "잘못된 id입니다.");
    }

    @Test
    void id_값_객체도_같은_규칙으로_검사한다() {
        assertThatThrownBy(() -> new PollId("short")).isInstanceOf(InvalidIdException.class);
        assertThatThrownBy(() -> new ParticipantId("short")).isInstanceOf(InvalidIdException.class);
        assertThat(PollId.generate().value()).hasSize(10);
        assertThat(ParticipantId.generate().value()).hasSize(10);
    }
}
