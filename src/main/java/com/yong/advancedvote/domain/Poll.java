package com.yong.advancedvote.domain;

import java.time.Instant;
import java.util.List;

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

    public Poll {
        options = List.copyOf(options);
    }
}
