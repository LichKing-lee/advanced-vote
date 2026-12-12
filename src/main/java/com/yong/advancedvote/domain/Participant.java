package com.yong.advancedvote.domain;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 투표에 한 번 참여한 사람 (SPEC 2장). {@code participants} 컬렉션에 그대로 저장된다 (SPEC 6장).
 * {@code answers}에는 단계를 고르거나 메모를 남긴 후보만 있다. 응답이 없는 후보는 불가다 (SPEC 3장).
 * {@link Poll}과 마찬가지로 통째로 {@code save()}하지 않는다. 참여할 때 {@code insert}하고, 이후에는 필요한 필드만 {@code $set}한다.
 */
@Document("participants")
public record Participant(
        @Id ParticipantId id,
        PollId pollId,
        String name,
        String editTokenHash,
        String pinHash,
        Instant createdAt,
        Instant updatedAt,
        List<Answer> answers) {

    public Participant {
        answers = List.copyOf(answers);
    }

    /** {@code optionId} 중복은 저장 전에 막는다 (SPEC 6장). 응답은 후보 수(최대 20개) 이하라 순차 탐색한다. */
    public Optional<Answer> answerFor(String optionId) {
        return answers.stream()
                .filter(answer -> answer.optionId().equals(optionId))
                .findFirst();
    }
}
