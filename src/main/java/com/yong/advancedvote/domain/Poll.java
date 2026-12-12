package com.yong.advancedvote.domain;

import java.time.Instant;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 투표 (SPEC 2장). {@code polls} 컬렉션에 그대로 저장된다 (SPEC 6장). 후보는 임베딩한다.
 * 동시성 때문에 통째로 {@code save()}하지 않는다. 생성할 때만 {@code insert}하고, 이후에는 조건부 업데이트를 쓴다.
 */
@Document("polls")
public record Poll(
        @Id String id,
        String title,
        String description,
        String adminTokenHash,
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
