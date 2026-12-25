package com.yong.advancedvoteapi.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class PollTest {

    private static final LocalDate JAN_1 = LocalDate.of(2027, 1, 1);
    private static final LocalDate JAN_3 = LocalDate.of(2027, 1, 3);
    private static final LocalDate JAN_4 = LocalDate.of(2027, 1, 4);

    @Test
    void 제목과_설명과_후보_날짜로_투표를_만든다() {
        Poll poll = Poll.create("신년 모임", "강남역 근처\n저녁 7시", Set.of(JAN_1));

        assertThat(poll.getId()).isNull();
        assertThat(poll.getTitle()).isEqualTo("신년 모임");
        assertThat(poll.getDescription()).isEqualTo("강남역 근처\n저녁 7시");
        assertThat(poll.getCandidateDates()).containsExactly(JAN_1);
    }

    @Test
    void 연속되지_않은_후보_날짜를_날짜순으로_정렬한다() {
        Poll poll = Poll.create("신년 모임", null, Set.of(JAN_4, JAN_1, JAN_3));

        assertThat(poll.getCandidateDates()).containsExactly(JAN_1, JAN_3, JAN_4);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void 설명이_비어_있으면_설명이_없는_투표를_만든다(String description) {
        Poll poll = Poll.create("신년 모임", description, Set.of(JAN_1));

        assertThat(poll.getDescription()).isNull();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void 제목이_비어_있으면_만들_수_없다(String title) {
        assertThatExceptionOfType(InvalidPollException.class).isThrownBy(() -> Poll.create(title, null, Set.of(JAN_1)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void 후보_날짜가_없으면_만들_수_없다(Set<LocalDate> candidateDates) {
        assertThatExceptionOfType(InvalidPollException.class).isThrownBy(() -> Poll.create("신년 모임", null, candidateDates));
    }
}
