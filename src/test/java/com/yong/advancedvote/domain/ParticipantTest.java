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
 * {@link Participant}의 MongoDB 매핑 테스트. 로컬 MongoDB가 필요하다 (docker compose up -d).
 * {@code @DataMongoTest}는 직접 만든 설정 클래스를 스캔하지 않으므로 {@link MongoConfig}를 직접 가져온다.
 */
@DataMongoTest
@Import(MongoConfig.class)
class ParticipantTest {

    @Autowired
    MongoTemplate mongoTemplate;

    @Test
    void SPEC_6장의_모양으로_저장된다() {
        Participant participant = participant(ParticipantId.generate());

        mongoTemplate.insert(participant);

        Document raw = mongoTemplate.getCollection("participants").find(eq("_id", participant.id().value())).first();
        assertThat(raw).isNotNull();
        // id 값 객체는 임베디드 다큐먼트가 아니라 문자열로 저장된다
        assertThat(raw.get("_id")).isEqualTo(participant.id().value());
        assertThat(raw.get("pollId")).isEqualTo(participant.pollId().value());
        assertThat(raw.get("editTokenHash")).isEqualTo(participant.editTokenHash().value());
        assertThat(raw.get("pinHash")).isEqualTo(participant.pinHash().value());
        assertThat(raw.keySet()).containsExactlyInAnyOrder(
                "_id", "pollId", "name", "editTokenHash", "pinHash", "createdAt", "updatedAt", "answers");
        assertThat(raw.get("createdAt")).isInstanceOf(Date.class);

        List<Document> answers = raw.getList("answers", Document.class);
        assertThat(answers).hasSize(3);
        // 메모만 있는 응답(불가)에는 level 키가 없다
        assertThat(answers.get(0)).containsOnlyKeys("optionId", "memo")
                .containsEntry("optionId", "o1")
                .containsEntry("memo", "출장");
        assertThat(answers.get(1)).containsOnlyKeys("optionId", "level", "memo")
                .containsEntry("level", "IF_NEEDED");
        // 단계만 있는 응답에는 memo 키가 없다
        assertThat(answers.get(2)).containsOnlyKeys("optionId", "level")
                .containsEntry("level", "GREAT");
    }

    @Test
    void 저장한_다큐먼트를_그대로_읽는다() {
        Participant participant = participant(ParticipantId.generate());
        mongoTemplate.insert(participant);

        Participant found = mongoTemplate.findById(participant.id(), Participant.class);

        assertThat(found).isEqualTo(participant);
    }

    @Test
    void toString에_해시가_나오지_않는다() {
        Participant participant = participant(ParticipantId.generate());

        assertThat(participant.toString())
                .doesNotContain(participant.editTokenHash().value())
                .doesNotContain(participant.pinHash().value());
    }

    /** MongoDB는 시각을 밀리초까지만 저장하므로, 비교할 수 있게 밀리초로 자른다. */
    private static Participant participant(ParticipantId id) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        return new Participant(
                id,
                PollId.generate(),
                "B",
                new TokenHash("sha256-hash"),
                new PinHash("$2a$10$bcrypt-hash"),
                now,
                now,
                List.of(
                        new Answer(new PollOptionId("o1"), null, "출장"),
                        new Answer(new PollOptionId("o2"), Level.IF_NEEDED, "약속 옮기면 가능"),
                        new Answer(new PollOptionId("o3"), Level.GREAT, null)));
    }
}
