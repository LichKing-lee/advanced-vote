package com.yong.advancedvote.domain;

import static com.yong.advancedvote.domain.Level.GREAT;
import static com.yong.advancedvote.domain.Level.IF_NEEDED;
import static org.assertj.core.api.Assertions.assertThat;

import com.yong.advancedvote.domain.PollResult.Status;
import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class PollResultCalculatorTest {

    @Test
    void 예시1_전원_가능한_후보가_1위가_된다() {
        List<PollOption> options = options("12/1", "12/2", "12/3", "12/4", "12/5");
        List<Participant> participants = List.of(
                participant("A", great("12/1"), great("12/2"), great("12/3")),
                participant("B", ifNeeded("12/2"), great("12/4"), great("12/5")),
                participant("C", great("12/1"), great("12/2"), great("12/5")));

        PollResult result = PollResultCalculator.calculate(options, participants);

        assertThat(result.status()).isEqualTo(Status.ALL_AVAILABLE);
        assertThat(result.participantCount()).isEqualTo(3);
        // 12/1과 12/5, 12/3과 12/4는 불가 수와 좋아요 수가 같아 등록 순서로 정해진다.
        assertThat(labels(result)).containsExactly("12/2", "12/1", "12/5", "12/3", "12/4");
        OptionTally winner = result.winner().orElseThrow();
        assertThat(winner.vetoCount()).isZero();
        assertThat(winner.greatCount()).isEqualTo(2);
        assertThat(winner.ifNeeded()).containsExactly("B");
    }

    @Test
    void 예시2_좋아요_수보다_불가_수를_먼저_본다() {
        List<PollOption> options = options("X", "Y");
        List<Participant> participants = List.of(
                participant("A", great("X"), ifNeeded("Y")),
                participant("B", ifNeeded("Y")),
                participant("C", great("X"), ifNeeded("Y")));

        PollResult result = PollResultCalculator.calculate(options, participants);

        assertThat(result.status()).isEqualTo(Status.ALL_AVAILABLE);
        assertThat(labels(result)).containsExactly("Y", "X");
    }

    @Test
    void 모든_후보에_불가가_있으면_불가가_가장_적은_후보와_불가_사유를_보여준다() {
        List<PollOption> options = options("P", "Q");
        List<Participant> participants = List.of(
                participant("A", great("P")),
                participant("B", memoOnly("P", "출장"), great("Q")),
                participant("C", ifNeeded("P")));

        PollResult result = PollResultCalculator.calculate(options, participants);

        assertThat(result.status()).isEqualTo(Status.NO_OPTION_FOR_ALL);
        assertThat(labels(result)).containsExactly("P", "Q");
        assertThat(result.winner().orElseThrow().vetoes()).containsExactly(new Veto("B", "출장"));
        assertThat(result.ranking().get(1).vetoes())
                .containsExactly(new Veto("A", null), new Veto("C", null));
    }

    @Test
    void 메모가_있어도_단계를_골랐으면_불가가_아니다() {
        List<PollOption> options = options("P");
        List<Participant> participants = List.of(
                participant("A", new Answer(id("P"), IF_NEEDED, "약속 옮기면 가능")));

        PollResult result = PollResultCalculator.calculate(options, participants);

        assertThat(result.status()).isEqualTo(Status.ALL_AVAILABLE);
        assertThat(result.winner().orElseThrow().ifNeeded()).containsExactly("A");
    }

    @Test
    void 불가_수가_같으면_좋아요가_많은_후보가_위다() {
        // 나중에 등록된 Q가 좋아요 1개로 위다.
        List<PollOption> options = options("P", "Q");
        List<Participant> participants = List.of(
                participant("A", ifNeeded("P"), great("Q")),
                participant("B", ifNeeded("P"), ifNeeded("Q")));

        PollResult result = PollResultCalculator.calculate(options, participants);

        assertThat(labels(result)).containsExactly("Q", "P");
    }

    @Test
    void 불가_수와_좋아요_수가_같으면_먼저_등록된_후보가_위다() {
        // 입력 순서와 등록 순서를 반대로 둔다.
        List<PollOption> options = List.of(new PollOption(id("Q"), "Q", 1), new PollOption(id("P"), "P", 0));
        List<Participant> participants = List.of(participant("A", great("P"), great("Q")));

        PollResult result = PollResultCalculator.calculate(options, participants);

        assertThat(labels(result)).containsExactly("P", "Q");
    }

    @Test
    void 응답한_참여자가_없으면_결과가_없다() {
        PollResult result = PollResultCalculator.calculate(options("P", "Q"), List.of());

        assertThat(result.status()).isEqualTo(Status.NO_RESPONSES);
        assertThat(result.participantCount()).isZero();
        assertThat(result.ranking()).isEmpty();
        assertThat(result.winner()).isEmpty();
    }

    /** 라벨을 id로도 쓰고, 넘긴 순서를 등록 순서로 쓴다. */
    private static List<PollOption> options(String... labels) {
        return IntStream.range(0, labels.length)
                .mapToObj(i -> new PollOption(id(labels[i]), labels[i], i))
                .toList();
    }

    /** 계산에 쓰지 않는 필드는 아무 값이나 채운다. */
    private static Participant participant(String name, Answer... answers) {
        Instant now = Instant.now();
        return new Participant(ParticipantId.generate(), PollId.generate(), name, new TokenHash("edit-token-hash"), new PinHash("pin-hash"), now, now, List.of(answers));
    }

    private static final List<String> LABELS = List.of("12/1", "12/2", "12/3", "12/4", "12/5", "X", "Y", "P", "Q");

    private static PollOptionId id(String label) {
        int index = LABELS.indexOf(label);
        if (index < 0) {
            throw new IllegalArgumentException("LABELS에 없는 라벨: " + label);
        }
        return new PollOptionId(index + 1);
    }

    private static Answer great(String label) {
        return new Answer(id(label), GREAT, null);
    }

    private static Answer ifNeeded(String label) {
        return new Answer(id(label), IF_NEEDED, null);
    }

    private static Answer memoOnly(String label, String memo) {
        return new Answer(id(label), null, memo);
    }

    private static List<String> labels(PollResult result) {
        return result.ranking().stream().map(tally -> tally.option().label()).toList();
    }
}
