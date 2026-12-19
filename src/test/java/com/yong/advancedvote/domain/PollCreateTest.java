package com.yong.advancedvote.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yong.advancedvote.domain.exception.ErrorCode;
import com.yong.advancedvote.domain.exception.InvalidInputException;
import java.time.Instant;
import java.util.ArrayList;
import java.text.Normalizer;
import java.util.List;
import java.util.stream.IntStream;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class PollCreateTest {

    private static final PollId ID = PollId.generate();
    private static final TokenHash ADMIN_TOKEN_HASH = new TokenHash("hash");
    private static final Instant NOW = Instant.parse("2026-12-13T10:30:45Z");
    private static final Instant DEADLINE = Instant.parse("2026-12-20T14:59:00Z");
    private static final List<String> OPTIONS = List.of("12/1", "12/2");

    @Test
    void 열린_투표를_만들고_후보_id를_1부터_매긴다() {
        Poll poll = Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", "강남역", List.of("12/1", "12/2", "12/3"), DEADLINE, NOW);

        assertThat(poll.id()).isEqualTo(ID);
        assertThat(poll.adminTokenHash()).isEqualTo(ADMIN_TOKEN_HASH);
        assertThat(poll.title()).isEqualTo("송년회");
        assertThat(poll.description()).isEqualTo("강남역");
        assertThat(poll.status()).isEqualTo(PollStatus.OPEN);
        assertThat(poll.deadline()).isEqualTo(DEADLINE);
        assertThat(poll.participantCount()).isZero();
        assertThat(poll.createdAt()).isEqualTo(NOW);
        assertThat(poll.updatedAt()).isEqualTo(NOW);
        assertThat(poll.options()).containsExactly(
                new PollOption(new PollOptionId(1), "12/1"),
                new PollOption(new PollOptionId(2), "12/2"),
                new PollOption(new PollOptionId(3), "12/3"));
    }

    @Test
    void 앞뒤_공백을_지우고_저장한다() {
        Poll poll = Poll.create(ID, ADMIN_TOKEN_HASH, "  송년회 ", "\t강남역\n", List.of(" 12/1", "12/2 "), DEADLINE, NOW);

        assertThat(poll.title()).isEqualTo("송년회");
        assertThat(poll.description()).isEqualTo("강남역");
        assertThat(poll.options()).extracting(PollOption::label).containsExactly("12/1", "12/2");
    }

    @Test
    void 줄_바꿈_없는_공백도_앞뒤에서_지운다() {
        Poll poll = Poll.create(
                ID, ADMIN_TOKEN_HASH, "\u00A0송년회\u3000", "\u00A0", List.of("서울\u00A0", "부산"), DEADLINE, NOW);

        assertThat(poll.title()).isEqualTo("송년회");
        assertThat(poll.description()).isNull();
        assertThat(poll.options()).extracting(PollOption::label).containsExactly("서울", "부산");
        assertInvalidInput(() -> Poll.create(ID, ADMIN_TOKEN_HASH, "\u00A0", null, OPTIONS, DEADLINE, NOW));
        assertInvalidInput(() ->
                Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", null, List.of("서울", "서울\u00A0"), DEADLINE, NOW));
    }

    @Test
    void 한글_자모_분리형은_합쳐서_저장하고_센다() {
        String nfd = Normalizer.normalize("송년회", Normalizer.Form.NFD);

        Poll poll = Poll.create(ID, ADMIN_TOKEN_HASH, nfd, null, List.of(nfd, "부산"), DEADLINE, NOW);

        assertThat(nfd).isNotEqualTo("송년회");
        assertThat(poll.title()).isEqualTo("송년회");
        assertThat(poll.options().getFirst().label()).isEqualTo("송년회");
        assertInvalidInput(() ->
                Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", null, List.of("송년회", nfd), DEADLINE, NOW));
    }

    @Test
    void 글자_수는_자모를_합친_뒤에_센다() {
        String nfd = Normalizer.normalize("가".repeat(50), Normalizer.Form.NFD);

        Poll poll = Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", null, List.of(nfd, "부산"), DEADLINE, NOW);

        assertThat(nfd.codePointCount(0, nfd.length())).isEqualTo(100);
        assertThat(poll.options().getFirst().label()).isEqualTo("가".repeat(50));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void 설명이_비어_있으면_없음으로_둔다(@Nullable String description) {
        Poll poll = Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", description, OPTIONS, DEADLINE, NOW);

        assertThat(poll.description()).isNull();
    }

    @Test
    void 글자_수는_코드_포인트로_센다() {
        String title = "🎉".repeat(100);

        Poll poll = Poll.create(ID, ADMIN_TOKEN_HASH, title, null, OPTIONS, DEADLINE, NOW);

        assertThat(title.length()).isEqualTo(200);
        assertThat(poll.title()).isEqualTo(title);
    }

    @Test
    void 제목은_100자까지다() {
        Poll.create(ID, ADMIN_TOKEN_HASH, "가".repeat(100), null, OPTIONS, DEADLINE, NOW);

        assertInvalidInput(() -> Poll.create(ID, ADMIN_TOKEN_HASH, "가".repeat(101), null, OPTIONS, DEADLINE, NOW));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void 제목이_비어_있으면_거절한다(String title) {
        assertInvalidInput(() -> Poll.create(ID, ADMIN_TOKEN_HASH, title, null, OPTIONS, DEADLINE, NOW));
    }

    @Test
    void 설명은_500자까지다() {
        Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", "가".repeat(500), OPTIONS, DEADLINE, NOW);

        assertInvalidInput(() -> Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", "가".repeat(501), OPTIONS, DEADLINE, NOW));
    }

    @Test
    void 후보는_2개부터_20개까지다() {
        Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", null, labels(2), DEADLINE, NOW);
        Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", null, labels(20), DEADLINE, NOW);

        assertInvalidInput(() -> Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", null, labels(1), DEADLINE, NOW));
        assertInvalidInput(() -> Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", null, labels(21), DEADLINE, NOW));
        assertInvalidInput(() -> Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", null, List.of(), DEADLINE, NOW));
    }

    @Test
    void 후보는_50자까지다() {
        Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", null, List.of("가".repeat(50), "12/2"), DEADLINE, NOW);

        assertInvalidInput(() ->
                Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", null, List.of("가".repeat(51), "12/2"), DEADLINE, NOW));
    }

    @Test
    void 빈_후보는_거절한다() {
        assertInvalidInput(() -> Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", null, List.of("12/1", " "), DEADLINE, NOW));
    }

    @Test
    void 공백을_지운_뒤_같은_후보는_거절한다() {
        assertInvalidInput(() ->
                Poll.create(ID, ADMIN_TOKEN_HASH, "송년회", null, List.of("12/1", " 12/1 "), DEADLINE, NOW));
    }

    @Test
    void 마감_시각의_초는_버린다() {
        Poll poll = Poll.create(
                ID, ADMIN_TOKEN_HASH, "송년회", null, OPTIONS, Instant.parse("2026-12-14T09:00:59.999Z"), NOW);

        assertThat(poll.deadline()).isEqualTo(Instant.parse("2026-12-14T09:00:00Z"));
    }

    @Test
    void 마감은_분으로_자른_지금부터_3분_뒤부터_가능하다() {
        Poll poll = Poll.create(
                ID, ADMIN_TOKEN_HASH, "송년회", null, OPTIONS, Instant.parse("2026-12-13T10:33:00Z"), NOW);

        assertThat(poll.deadline()).isEqualTo(Instant.parse("2026-12-13T10:33:00Z"));
        assertInvalidInput(() -> Poll.create(
                ID, ADMIN_TOKEN_HASH, "송년회", null, OPTIONS, Instant.parse("2026-12-13T10:32:59Z"), NOW));
        assertInvalidInput(() -> Poll.create(
                ID, ADMIN_TOKEN_HASH, "송년회", null, OPTIONS, Instant.parse("2026-12-12T10:00:00Z"), NOW));
    }

    @Test
    void 마감은_분으로_자른_지금부터_1년_뒤까지_가능하다() {
        Poll poll = Poll.create(
                ID, ADMIN_TOKEN_HASH, "송년회", null, OPTIONS, Instant.parse("2027-12-13T10:30:59Z"), NOW);

        assertThat(poll.deadline()).isEqualTo(Instant.parse("2027-12-13T10:30:00Z"));
        assertInvalidInput(() -> Poll.create(
                ID, ADMIN_TOKEN_HASH, "송년회", null, OPTIONS, Instant.parse("2027-12-13T10:31:00Z"), NOW));
    }

    @Test
    void 마감_상한_1년은_한국_시간_달력으로_센다() {
        Instant marchFirstInKorea = Instant.parse("2027-02-28T15:30:00Z");
        Instant nextMarchFirstInKorea = Instant.parse("2028-02-29T15:30:00Z");

        Poll poll = Poll.create(
                ID, ADMIN_TOKEN_HASH, "송년회", null, OPTIONS, nextMarchFirstInKorea, marchFirstInKorea);

        assertThat(poll.deadline()).isEqualTo(nextMarchFirstInKorea);
        assertInvalidInput(() -> Poll.create(
                ID, ADMIN_TOKEN_HASH, "송년회", null, OPTIONS,
                nextMarchFirstInKorea.plusSeconds(60), marchFirstInKorea));
    }

    private static List<String> labels(int count) {
        List<String> labels = new ArrayList<>();
        IntStream.rangeClosed(1, count).forEach(i -> labels.add("후보" + i));
        return labels;
    }

    private static void assertInvalidInput(ThrowingCallable create) {
        assertThatThrownBy(create)
                .isInstanceOf(InvalidInputException.class)
                .extracting("errorCode")
                .isEqualTo(new ErrorCode("ERROR"));
    }
}
