package com.yong.advancedvote.persistence;

import static com.mongodb.client.model.Filters.eq;
import static org.assertj.core.api.Assertions.assertThat;

import com.yong.advancedvote.domain.PollOption;
import com.yong.advancedvote.domain.PollStatus;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;

/**
 * 로컬 MongoDB가 필요하다 (docker compose up -d).
 * {@code @DataMongoTest}는 직접 만든 설정 클래스를 스캔하지 않으므로 {@link MongoConfig}를 직접 가져온다.
 */
@DataMongoTest
@Import(MongoConfig.class)
class PollDocumentTest {

    @Autowired
    MongoTemplate mongoTemplate;

    @Test
    void SPEC_6장의_모양으로_저장된다() {
        PollDocument poll = poll(UUID.randomUUID().toString());

        mongoTemplate.insert(poll);

        Document raw = mongoTemplate.getCollection("polls").find(eq("_id", poll.id())).first();
        assertThat(raw).isNotNull();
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
        PollDocument poll = poll(UUID.randomUUID().toString());
        mongoTemplate.insert(poll);

        PollDocument found = mongoTemplate.findById(poll.id(), PollDocument.class);

        assertThat(found).isEqualTo(poll);
    }

    @Test
    void 후보를_도메인_타입으로_바꾼다() {
        PollDocument poll = poll("any");

        assertThat(poll.toPollOptions()).containsExactly(
                new PollOption("o1", "12/1", 0),
                new PollOption("o2", "12/2", 1));
    }

    /** MongoDB는 시각을 밀리초까지만 저장하므로, 비교할 수 있게 밀리초로 자른다. */
    private static PollDocument poll(String id) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        return new PollDocument(
                id,
                "12월 송년회 날짜",
                "저녁 7시 강남역 근처",
                "sha256-hash",
                PollStatus.OPEN,
                now.plus(3, ChronoUnit.DAYS),
                0,
                now,
                now,
                List.of(new PollDocument.Option("o1", "12/1", 0), new PollDocument.Option("o2", "12/2", 1)));
    }
}
