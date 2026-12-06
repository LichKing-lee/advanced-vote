package com.yong.advancedvote.persistence;

import com.yong.advancedvote.domain.PollOption;
import com.yong.advancedvote.domain.PollStatus;
import java.time.Instant;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * {@code polls} 컬렉션의 다큐먼트 (SPEC 6장).
 * 저장 모양만 나타내며, 결과 계산에는 {@link #toPollOptions()}로 도메인 타입을 만들어 넘긴다.
 * 동시성 때문에 이 다큐먼트를 통째로 {@code save()}하지 않는다. 생성할 때만 {@code insert}하고, 이후에는 조건부 업데이트를 쓴다.
 */
@Document("polls")
public record PollDocument(
        @Id String id,
        String title,
        String description,
        String adminTokenHash,
        PollStatus status,
        Instant deadline,
        int participantCount,
        Instant createdAt,
        Instant updatedAt,
        List<Option> options) {

    public PollDocument {
        options = List.copyOf(options);
    }

    /**
     * 투표 다큐먼트에 임베딩된 후보. 투표와 수명이 같아 투표 다큐먼트 안에서만 의미가 있으므로 중첩 타입으로 둔다.
     * {@code id}는 {@code @Field("id")}로 이름을 고정한다. 그렇지 않으면 Spring Data가 {@code id} 속성을 {@code _id}로 저장한다.
     */
    public record Option(@Field("id") String id, String label, int order) {

        PollOption toDomain() {
            return new PollOption(id, label, order);
        }
    }

    public List<PollOption> toPollOptions() {
        return options.stream().map(Option::toDomain).toList();
    }
}
