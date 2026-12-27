package com.yong.advancedvoteapi.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class BallotTest {

    private static final LocalDate JAN_1 = LocalDate.of(2027, 1, 1);
    private static final LocalDate JAN_2 = LocalDate.of(2027, 1, 2);
    private static final LocalDate JAN_3 = LocalDate.of(2027, 1, 3);
    private static final LocalDate JAN_4 = LocalDate.of(2027, 1, 4);

    private static final String PIN = "0123";

    @Test
    void 일순위와_이순위_날짜로_응답을_만든다() {
        Poll poll = createPoll(JAN_1, JAN_3);
        Ballot ballot = Ballot.create(poll, "민수", PIN, Set.of(JAN_1), Set.of(JAN_3));

        assertThat(ballot.getId()).isNull();
        assertThat(ballot.getPollId()).isEqualTo(poll.getId());
        assertThat(ballot.getParticipantName()).isEqualTo("민수");
        assertThat(ballot.getFirstChoiceDates()).containsExactly(JAN_1);
        assertThat(ballot.getSecondChoiceDates()).containsExactly(JAN_3);
    }

    @Test
    void 고른_날짜를_날짜순으로_정렬한다() {
        Poll poll = createPoll(JAN_1, JAN_3, JAN_4);
        Ballot firstOnly = Ballot.create(poll, "민수", PIN, Set.of(JAN_4, JAN_1, JAN_3), Set.of());
        Ballot secondOnly = Ballot.create(poll, "영희", PIN, Set.of(), Set.of(JAN_4, JAN_1, JAN_3));

        assertThat(firstOnly.getFirstChoiceDates()).containsExactly(JAN_1, JAN_3, JAN_4);
        assertThat(secondOnly.getSecondChoiceDates()).containsExactly(JAN_1, JAN_3, JAN_4);
    }

    @Test
    void 가능한_날짜가_없어도_응답을_만든다() {
        Poll poll = createPoll(JAN_1);
        Ballot ballot = Ballot.create(poll, "민수", PIN, Set.of(), Set.of());

        assertThat(ballot.getFirstChoiceDates()).isEmpty();
        assertThat(ballot.getSecondChoiceDates()).isEmpty();
    }

    @Test
    void 이름의_앞뒤_공백을_제거한다() {
        Poll poll = createPoll(JAN_1);
        Ballot ballot = Ballot.create(poll, " 민수 ", PIN, Set.of(JAN_1), Set.of());

        assertThat(ballot.getParticipantName()).isEqualTo("민수");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void 이름이_비어_있으면_만들_수_없다(String participantName) {
        Poll poll = createPoll(JAN_1);

        assertInvalid(poll, participantName, PIN, Set.of(JAN_1), Set.of(), "참여자 이름은 비어 있을 수 없습니다.");
    }

    @Test
    void 이름은_앞뒤_공백을_빼고_20자까지_쓸_수_있다() {
        Poll poll = createPoll(JAN_1);

        assertThat(Ballot.create(poll, " " + "가".repeat(20) + " ", PIN, Set.of(JAN_1), Set.of()).getParticipantName()).hasSize(20);
        assertInvalid(poll, "가".repeat(21), PIN, Set.of(JAN_1), Set.of(), "참여자 이름은 20자를 넘을 수 없습니다.");
    }

    @Test
    void PIN이_숫자_4자리가_아니면_만들_수_없다() {
        Poll poll = createPoll(JAN_1);

        assertThatExceptionOfType(InvalidPinException.class)
                .isThrownBy(() -> Ballot.create(poll, "민수", "123", Set.of(JAN_1), Set.of()));
    }

    @Test
    void PIN으로_본인을_확인한다() {
        Poll poll = createPoll(JAN_1);
        Ballot ballot = Ballot.create(poll, "민수", PIN, Set.of(JAN_1), Set.of());

        assertThat(ballot.matchesPin(PIN)).isTrue();
        assertThat(ballot.matchesPin("9999")).isFalse();
    }

    @Test
    void 날짜_목록이_null이면_만들_수_없다() {
        Poll poll = createPoll(JAN_1);

        assertInvalid(poll, "민수", PIN, null, Set.of(), "1순위와 2순위 날짜 목록이 필요합니다.");
        assertInvalid(poll, "민수", PIN, Set.of(), null, "1순위와 2순위 날짜 목록이 필요합니다.");
    }

    @Test
    void 고른_날짜에_null이_있으면_만들_수_없다() {
        Poll poll = createPoll(JAN_1);
        Set<LocalDate> datesWithNull = new HashSet<>(Arrays.asList(JAN_1, null));

        assertInvalid(poll, "민수", PIN, datesWithNull, Set.of(), "고른 날짜에 빈 값이 있을 수 없습니다.");
        assertInvalid(poll, "민수", PIN, Set.of(), datesWithNull, "고른 날짜에 빈 값이 있을 수 없습니다.");
    }

    @Test
    void 같은_날짜를_일순위와_이순위로_함께_고를_수_없다() {
        Poll poll = createPoll(JAN_1, JAN_3);

        assertInvalid(poll, "민수", PIN, Set.of(JAN_1, JAN_3), Set.of(JAN_3), "같은 날짜를 1순위와 2순위로 함께 고를 수 없습니다.");
    }

    @Test
    void 후보에_없는_날짜는_고를_수_없다() {
        Poll poll = createPoll(JAN_1, JAN_3);

        assertInvalid(poll, "민수", PIN, Set.of(JAN_2), Set.of(), "후보에 없는 날짜는 고를 수 없습니다.");
        assertInvalid(poll, "민수", PIN, Set.of(), Set.of(JAN_2), "후보에 없는 날짜는 고를 수 없습니다.");
    }

    @Test
    void 고른_날짜를_새로운_날짜로_모두_바꾼다() {
        Poll poll = createPoll(JAN_1, JAN_3, JAN_4);
        Ballot ballot = Ballot.create(poll, "민수", PIN, Set.of(JAN_1), Set.of(JAN_3));

        ballot.changeDates(poll, Set.of(JAN_4, JAN_3), Set.of());

        assertThat(ballot.getFirstChoiceDates()).containsExactly(JAN_3, JAN_4);
        assertThat(ballot.getSecondChoiceDates()).isEmpty();
    }

    @Test
    void 잘못된_날짜로는_바꿀_수_없고_기존_날짜를_유지한다() {
        Poll poll = createPoll(JAN_1, JAN_3);
        Ballot ballot = Ballot.create(poll, "민수", PIN, Set.of(JAN_1), Set.of(JAN_3));

        assertThatExceptionOfType(InvalidBallotException.class)
                .isThrownBy(() -> ballot.changeDates(poll, Set.of(JAN_3), Set.of(JAN_2)))
                .withMessage("후보에 없는 날짜는 고를 수 없습니다.");
        assertThat(ballot.getFirstChoiceDates()).containsExactly(JAN_1);
        assertThat(ballot.getSecondChoiceDates()).containsExactly(JAN_3);
    }

    private Poll createPoll(LocalDate... candidateDates) {
        Poll poll = Poll.create("신년 모임", null, PIN, Set.of(candidateDates));
        ReflectionTestUtils.setField(poll, "id", "poll-1");
        return poll;
    }

    private void assertInvalid(Poll poll, String participantName, String plainPin, Set<LocalDate> firstChoiceDates, Set<LocalDate> secondChoiceDates, String message) {
        assertThatExceptionOfType(InvalidBallotException.class)
                .isThrownBy(() -> Ballot.create(poll, participantName, plainPin, firstChoiceDates, secondChoiceDates))
                .withMessage(message);
    }
}
