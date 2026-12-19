package com.yong.advancedvote.domain;

import com.yong.advancedvote.domain.exception.InvalidInputException;
import java.text.Normalizer;
import java.time.Duration;
import java.time.Instant;
import java.time.Period;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("polls")
public record Poll(
        @Id PollId id,
        String title,
        @Nullable String description,
        TokenHash adminTokenHash,
        PollStatus status,
        Instant deadline,
        int participantCount,
        Instant createdAt,
        Instant updatedAt,
        List<PollOption> options) {

    private static final int TITLE_MAX = 100;
    private static final int DESCRIPTION_MAX = 500;
    private static final int OPTION_LABEL_MAX = 50;
    private static final int OPTIONS_MIN = 2;
    private static final int OPTIONS_MAX = 20;
    private static final Duration DEADLINE_MIN_LEAD = Duration.ofMinutes(3);
    private static final Period DEADLINE_MAX_LEAD = Period.ofYears(1);
    private static final ZoneId KOREA = ZoneId.of("Asia/Seoul");

    public Poll {
        options = List.copyOf(options);
    }

    public static Poll create(
            PollId id,
            TokenHash adminTokenHash,
            String title,
            @Nullable String description,
            List<String> optionLabels,
            Instant deadline,
            Instant now) {
        return new Poll(
                id,
                validTitle(title),
                validDescription(description),
                adminTokenHash,
                PollStatus.OPEN,
                validDeadline(deadline, now),
                0,
                now,
                now,
                validOptions(optionLabels));
    }

    private static String validTitle(String title) {
        String stripped = normalize(title);
        int length = codePoints(stripped);
        if (length < 1 || length > TITLE_MAX) {
            throw new InvalidInputException(
                    "제목 길이 " + length + "자", "제목은 1~" + TITLE_MAX + "자로 입력해 주세요.");
        }
        return stripped;
    }

    private static @Nullable String validDescription(@Nullable String description) {
        String stripped = description == null ? "" : normalize(description);
        if (stripped.isEmpty()) {
            return null;
        }
        int length = codePoints(stripped);
        if (length > DESCRIPTION_MAX) {
            throw new InvalidInputException(
                    "설명 길이 " + length + "자", "설명은 " + DESCRIPTION_MAX + "자까지 입력할 수 있어요.");
        }
        return stripped;
    }

    private static List<PollOption> validOptions(List<String> labels) {
        int count = labels.size();
        if (count < OPTIONS_MIN || count > OPTIONS_MAX) {
            throw new InvalidInputException(
                    "후보 " + count + "개", "후보는 " + OPTIONS_MIN + "~" + OPTIONS_MAX + "개로 입력해 주세요.");
        }
        List<PollOption> options = new ArrayList<>(count);
        Set<String> seen = new HashSet<>();
        for (String label : labels) {
            String stripped = normalize(label);
            int length = codePoints(stripped);
            if (length < 1 || length > OPTION_LABEL_MAX) {
                throw new InvalidInputException(
                        (options.size() + 1) + "번째 후보 길이 " + length + "자",
                        "후보는 1~" + OPTION_LABEL_MAX + "자로 입력해 주세요.");
            }
            if (!seen.add(stripped)) {
                throw new InvalidInputException(
                        (options.size() + 1) + "번째 후보가 앞의 후보와 같음", "같은 후보를 두 번 입력할 수 없어요.");
            }
            options.add(new PollOption(new PollOptionId(options.size() + 1), stripped));
        }
        return options;
    }

    private static Instant validDeadline(Instant deadline, Instant now) {
        Instant truncated = deadline.truncatedTo(ChronoUnit.MINUTES);
        Instant nowMinute = now.truncatedTo(ChronoUnit.MINUTES);
        Instant earliest = nowMinute.plus(DEADLINE_MIN_LEAD);
        Instant latest = nowMinute.atZone(KOREA).plus(DEADLINE_MAX_LEAD).toInstant();
        if (truncated.isBefore(earliest)) {
            throw new InvalidInputException(
                    "마감 " + truncated + "이 최소 " + earliest + "보다 이름",
                    "마감 시각은 지금부터 " + DEADLINE_MIN_LEAD.toMinutes() + "분 뒤 이후로 정해 주세요.");
        }
        if (truncated.isAfter(latest)) {
            throw new InvalidInputException(
                    "마감 " + truncated + "이 최대 " + latest + "보다 늦음",
                    "마감 시각은 지금부터 " + DEADLINE_MAX_LEAD.getYears() + "년 안으로 정해 주세요.");
        }
        return truncated;
    }

    private static String normalize(String value) {
        String nfc = Normalizer.normalize(value, Normalizer.Form.NFC);
        int start = 0;
        int end = nfc.length();
        while (start < end && isSpace(nfc.codePointAt(start))) {
            start += Character.charCount(nfc.codePointAt(start));
        }
        while (end > start && isSpace(nfc.codePointBefore(end))) {
            end -= Character.charCount(nfc.codePointBefore(end));
        }
        return nfc.substring(start, end);
    }

    private static boolean isSpace(int codePoint) {
        return Character.isWhitespace(codePoint) || Character.isSpaceChar(codePoint);
    }

    private static int codePoints(String value) {
        return value.codePointCount(0, value.length());
    }
}
