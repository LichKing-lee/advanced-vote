package com.yong.advancedvote.domain;

import com.yong.advancedvote.domain.exception.InvalidInputException;
import java.time.Duration;
import java.time.Instant;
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
        @Nullable Instant deadline,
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

    public Poll {
        options = List.copyOf(options);
    }

    public static Poll create(
            PollId id,
            TokenHash adminTokenHash,
            @Nullable String title,
            @Nullable String description,
            @Nullable List<@Nullable String> optionLabels,
            @Nullable Instant deadline,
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

    private static String validTitle(@Nullable String title) {
        String stripped = title == null ? "" : title.strip();
        int length = codePoints(stripped);
        if (length < 1 || length > TITLE_MAX) {
            throw new InvalidInputException(
                    "제목 길이 " + length + "자", "제목은 1~" + TITLE_MAX + "자로 입력해 주세요.");
        }
        return stripped;
    }

    private static @Nullable String validDescription(@Nullable String description) {
        if (description == null || description.isBlank()) {
            return null;
        }
        String stripped = description.strip();
        int length = codePoints(stripped);
        if (length > DESCRIPTION_MAX) {
            throw new InvalidInputException(
                    "설명 길이 " + length + "자", "설명은 " + DESCRIPTION_MAX + "자까지 입력할 수 있어요.");
        }
        return stripped;
    }

    private static List<PollOption> validOptions(@Nullable List<@Nullable String> labels) {
        int count = labels == null ? 0 : labels.size();
        if (count < OPTIONS_MIN || count > OPTIONS_MAX) {
            throw new InvalidInputException(
                    "후보 " + count + "개", "후보는 " + OPTIONS_MIN + "~" + OPTIONS_MAX + "개로 입력해 주세요.");
        }
        List<PollOption> options = new ArrayList<>(count);
        Set<String> seen = new HashSet<>();
        for (String label : labels) {
            String stripped = label == null ? "" : label.strip();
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

    private static @Nullable Instant validDeadline(@Nullable Instant deadline, Instant now) {
        if (deadline == null) {
            return null;
        }
        Instant truncated = deadline.truncatedTo(ChronoUnit.MINUTES);
        Instant earliest = now.truncatedTo(ChronoUnit.MINUTES).plus(DEADLINE_MIN_LEAD);
        if (truncated.isBefore(earliest)) {
            throw new InvalidInputException(
                    "마감 " + truncated + "이 최소 " + earliest + "보다 이름",
                    "마감 시각은 지금부터 " + DEADLINE_MIN_LEAD.toMinutes() + "분 뒤 이후로 정해 주세요.");
        }
        return truncated;
    }

    private static int codePoints(String value) {
        return value.codePointCount(0, value.length());
    }
}
