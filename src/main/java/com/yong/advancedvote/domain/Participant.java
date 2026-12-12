package com.yong.advancedvote.domain;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("participants")
public record Participant(
        @Id ParticipantId id,
        PollId pollId,
        String name,
        TokenHash editTokenHash,
        PinHash pinHash,
        Instant createdAt,
        Instant updatedAt,
        List<Answer> answers) {

    public Participant {
        answers = List.copyOf(answers);
    }

    public Optional<Answer> answerFor(PollOptionId optionId) {
        return answers.stream()
                .filter(answer -> answer.optionId().equals(optionId))
                .findFirst();
    }
}
