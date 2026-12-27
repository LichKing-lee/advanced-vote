package com.yong.advancedvoteapi.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class PollTest {

    private static final LocalDate JAN_1 = LocalDate.of(2027, 1, 1);
    private static final LocalDate JAN_3 = LocalDate.of(2027, 1, 3);
    private static final LocalDate JAN_4 = LocalDate.of(2027, 1, 4);

    private static final String PIN = "0123";

    @Test
    void 제목과_설명과_후보_날짜로_투표를_만든다() {
        Poll poll = Poll.create("신년 모임", "강남역 근처\n저녁 7시", PIN, Set.of(JAN_1));

        assertThat(poll.getId()).isNull();
        assertThat(poll.getTitle()).isEqualTo("신년 모임");
        assertThat(poll.getDescription()).isEqualTo("강남역 근처\n저녁 7시");
        assertThat(poll.getCandidateDates()).containsExactly(JAN_1);
    }

    @Test
    void 연속되지_않은_후보_날짜를_날짜순으로_정렬한다() {
        Poll poll = Poll.create("신년 모임", null, PIN, Set.of(JAN_4, JAN_1, JAN_3));

        assertThat(poll.getCandidateDates()).containsExactly(JAN_1, JAN_3, JAN_4);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void 설명이_비어_있으면_설명이_없는_투표를_만든다(String description) {
        Poll poll = Poll.create("신년 모임", description, PIN, Set.of(JAN_1));

        assertThat(poll.getDescription()).isNull();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void 제목이_비어_있으면_만들_수_없다(String title) {
        assertThatExceptionOfType(InvalidPollException.class)
                .isThrownBy(() -> Poll.create(title, null, PIN, Set.of(JAN_1)))
                .withMessage("투표 제목은 비어 있을 수 없습니다.");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void 후보_날짜가_없으면_만들_수_없다(Set<LocalDate> candidateDates) {
        assertThatExceptionOfType(InvalidPollException.class)
                .isThrownBy(() -> Poll.create("신년 모임", null, PIN, candidateDates))
                .withMessage("후보 날짜는 하나 이상이어야 합니다.");
    }

    @Test
    void 제목은_50자까지_쓸_수_있다() {
        assertThat(Poll.create("가".repeat(50), null, PIN, Set.of(JAN_1)).getTitle()).hasSize(50);

        assertThatExceptionOfType(InvalidPollException.class)
                .isThrownBy(() -> Poll.create("가".repeat(51), null, PIN, Set.of(JAN_1)))
                .withMessage("투표 제목은 50자를 넘을 수 없습니다.");
    }

    @Test
    void 설명은_500자까지_쓸_수_있다() {
        assertThat(Poll.create("신년 모임", "가".repeat(500), PIN, Set.of(JAN_1)).getDescription()).hasSize(500);

        assertThatExceptionOfType(InvalidPollException.class)
                .isThrownBy(() -> Poll.create("신년 모임", "가".repeat(501), PIN, Set.of(JAN_1)))
                .withMessage("투표 설명은 500자를 넘을 수 없습니다.");
    }

    @Test
    void 이모지를_한_글자로_센다() {
        Poll poll = Poll.create("🎉".repeat(50), null, PIN, Set.of(JAN_1));

        assertThat(poll.getTitle()).isEqualTo("🎉".repeat(50));
    }

    @Test
    void 후보_날짜에_null이_있으면_만들_수_없다() {
        Set<LocalDate> candidateDates = new HashSet<>(Arrays.asList(JAN_1, null));

        assertThatExceptionOfType(InvalidPollException.class)
                .isThrownBy(() -> Poll.create("신년 모임", null, PIN, candidateDates))
                .withMessage("후보 날짜에 빈 값이 있을 수 없습니다.");
    }

    @Test
    void PIN이_숫자_4자리가_아니면_만들_수_없다() {
        assertThatExceptionOfType(InvalidPinException.class)
                .isThrownBy(() -> Poll.create("신년 모임", null, "123", Set.of(JAN_1)));
    }

    @Test
    void PIN으로_만든_사람을_확인한다() {
        Poll poll = Poll.create("신년 모임", null, PIN, Set.of(JAN_1));

        assertThat(poll.matchesPin(PIN)).isTrue();
        assertThat(poll.matchesPin("9999")).isFalse();
    }

    @Test
    void 참석_가능_인원이_많은_날짜를_우선한다() {
        Poll poll = createPoll(JAN_1, JAN_3);
        List<Ballot> ballots = List.of(
                createBallot(poll, Set.of(JAN_1), Set.of(JAN_3)),
                createBallot(poll, Set.of(JAN_1), Set.of(JAN_3)),
                createBallot(poll, Set.of(), Set.of(JAN_3)));

        assertThat(poll.rankDates(ballots)).containsExactly(
                new DateRank(1, JAN_3, 0, 3),
                new DateRank(2, JAN_1, 2, 0));
    }

    @Test
    void 참석_가능_인원이_같으면_일순위가_많은_날짜를_우선한다() {
        Poll poll = createPoll(JAN_1, JAN_3);
        List<Ballot> ballots = List.of(
                createBallot(poll, Set.of(JAN_1, JAN_3), Set.of()),
                createBallot(poll, Set.of(JAN_3), Set.of(JAN_1)));

        assertThat(poll.rankDates(ballots)).containsExactly(
                new DateRank(1, JAN_3, 2, 0),
                new DateRank(2, JAN_1, 1, 1));
    }

    @Test
    void 동점인_날짜는_공동_순위로_하고_날짜순으로_나열한다() {
        Poll poll = createPoll(JAN_1, JAN_3, JAN_4);
        List<Ballot> ballots = List.of(
                createBallot(poll, Set.of(JAN_3), Set.of(JAN_4)),
                createBallot(poll, Set.of(JAN_4), Set.of(JAN_3)));

        assertThat(poll.rankDates(ballots)).containsExactly(
                new DateRank(1, JAN_3, 1, 1),
                new DateRank(1, JAN_4, 1, 1),
                new DateRank(3, JAN_1, 0, 0));
    }

    @Test
    void 응답이_없으면_모든_날짜가_공동_1위다() {
        Poll poll = createPoll(JAN_1, JAN_3);

        assertThat(poll.rankDates(List.of())).containsExactly(
                new DateRank(1, JAN_1, 0, 0),
                new DateRank(1, JAN_3, 0, 0));
    }

    @Test
    void 제목과_설명과_후보_날짜를_수정한다() {
        Poll poll = Poll.create("신년 모임", "강남역 근처", PIN, Set.of(JAN_1, JAN_3));

        poll.edit("송년 모임", " ", Set.of(JAN_4, JAN_3), List.of());

        assertThat(poll.getTitle()).isEqualTo("송년 모임");
        assertThat(poll.getDescription()).isNull();
        assertThat(poll.getCandidateDates()).containsExactly(JAN_3, JAN_4);
        assertThat(poll.matchesPin(PIN)).isTrue();
    }

    @Test
    void 응답에서_고른_날짜는_뺄_수_없고_기존_내용을_유지한다() {
        Poll poll = createPoll(JAN_1, JAN_3, JAN_4);
        List<Ballot> ballots = List.of(createBallot(poll, Set.of(JAN_1), Set.of(JAN_3)));

        assertThatExceptionOfType(InvalidPollException.class)
                .isThrownBy(() -> poll.edit("송년 모임", null, Set.of(JAN_4), ballots))
                .withMessage("이미 응답에서 고른 날짜는 뺄 수 없습니다. (2027-01-01, 2027-01-03)");
        assertThat(poll.getTitle()).isEqualTo("신년 모임");
        assertThat(poll.getCandidateDates()).containsExactly(JAN_1, JAN_3, JAN_4);
    }

    @Test
    void 아무도_고르지_않은_날짜는_뺄_수_있다() {
        Poll poll = createPoll(JAN_1, JAN_3, JAN_4);
        List<Ballot> ballots = List.of(createBallot(poll, Set.of(JAN_1), Set.of(JAN_3)));

        poll.edit("신년 모임", null, Set.of(JAN_1, JAN_3), ballots);

        assertThat(poll.getCandidateDates()).containsExactly(JAN_1, JAN_3);
    }

    @Test
    void 수정할_때도_입력을_검증한다() {
        Poll poll = createPoll(JAN_1);

        assertThatExceptionOfType(InvalidPollException.class)
                .isThrownBy(() -> poll.edit(" ", null, Set.of(JAN_1), List.of()))
                .withMessage("투표 제목은 비어 있을 수 없습니다.");
        assertThatExceptionOfType(InvalidPollException.class)
                .isThrownBy(() -> poll.edit("신년 모임", null, Set.of(), List.of()))
                .withMessage("후보 날짜는 하나 이상이어야 합니다.");
    }

    private Poll createPoll(LocalDate... candidateDates) {
        return Poll.create("신년 모임", null, PIN, Set.of(candidateDates));
    }

    private Ballot createBallot(Poll poll, Set<LocalDate> firstChoiceDates, Set<LocalDate> secondChoiceDates) {
        return Ballot.create(poll, "민수", PIN, firstChoiceDates, secondChoiceDates);
    }
}
