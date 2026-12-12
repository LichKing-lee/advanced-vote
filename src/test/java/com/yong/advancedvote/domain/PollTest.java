package com.yong.advancedvote.domain;

import static com.mongodb.client.model.Filters.eq;
import static org.assertj.core.api.Assertions.assertThat;

import com.yong.advancedvote.persistence.MongoConfig;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;

/**
 * {@link Poll}의 MongoDB 매핑 테스트. 로컬 MongoDB가 필요하다 (docker compose up -d).
 * {@code @DataMongoTest}는 직접 만든 설정 클래스를 스캔하지 않으므로 {@link MongoConfig}를 직접 가져온다.
 */
@DataMongoTest
@Import(MongoConfig.class)
class PollTest {

    @Autowired
    MongoTemplate mongoTemplate;

    @Test
    void SPEC_6장의_모양으로_저장된다() {
        Poll poll = poll(PollId.generate());

        mongoTemplate.insert(poll);

        Document raw = mongoTemplate.getCollection("polls").find(eq("_id", poll.id().value())).first();
        assertThat(raw).isNotNull();
        // id 값 객체는 임베디드 다큐먼트가 아니라 문자열로 저장된다
        assertThat(raw.get("_id")).isEqualTo(poll.id().value());
        assertThat(raw.get("adminTokenHash")).isEqualTo(poll.adminTokenHash().value());
        assertThat(raw.keySet()).containsExactlyInAnyOrder(
                "_id", "title", "description", "adminTokenHash", "status", "deadline",
                "participantCount", "createdAt", "updatedAt", "options");
        assertThat(raw.get("status")).isEqualTo("OPEN");
        assertThat(raw.get("deadline")).isInstanceOf(Date.class);

        List<Document> options = raw.getList("options", Document.class);
        assertThat(options).hasSize(2);
        assertThat(options.getFirst()).containsEntry("id", "o1")
                .containsEntry("label", "12/1")
                .containsEntry("order", 0)
                .doesNotContainKey("_id");
    }

    @Test
    void 저장한_다큐먼트를_그대로_읽는다() {
        Poll poll = poll(PollId.generate());
        mongoTemplate.insert(poll);

        Poll found = mongoTemplate.findById(poll.id(), Poll.class);

        assertThat(found).isEqualTo(poll);
    }

    @Test
    void toString에_관리_토큰_해시가_나오지_않는다() {
        Poll poll = poll(PollId.generate());

        assertThat(poll.toString()).doesNotContain(poll.adminTokenHash().value());
    }

    /** MongoDB는 시각을 밀리초까지만 저장하므로, 비교할 수 있게 밀리초로 자른다. */
    private static Poll poll(PollId id) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        return new Poll(
                id,
                "12월 송년회 날짜",
                "저녁 7시 강남역 근처",
                new TokenHash("sha256-hash"),
                PollStatus.OPEN,
                now.plus(3, ChronoUnit.DAYS),
                0,
                now,
                now,
                List.of(new PollOption(new PollOptionId("o1"), "12/1", 0), new PollOption(new PollOptionId("o2"), "12/2", 1)));
    }
}
