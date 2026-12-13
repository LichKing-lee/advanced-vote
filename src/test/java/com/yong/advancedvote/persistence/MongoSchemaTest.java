package com.yong.advancedvote.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yong.advancedvote.domain.Answer;
import com.yong.advancedvote.domain.Level;
import com.yong.advancedvote.domain.Participant;
import com.yong.advancedvote.domain.ParticipantId;
import com.yong.advancedvote.domain.PinHash;
import com.yong.advancedvote.domain.Poll;
import com.yong.advancedvote.domain.PollId;
import com.yong.advancedvote.domain.PollOptionId;
import com.yong.advancedvote.domain.TokenHash;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexField;
import org.springframework.data.mongodb.core.index.IndexInfo;

/**
 * {@link MongoSchema} 테스트. 로컬 MongoDB가 필요하다 (docker compose up -d).
 * {@code @DataMongoTest}는 {@code @Component}를 스캔하지 않으므로 {@link MongoSchema}를 직접 가져온다.
 */
@DataMongoTest
@Import({MongoConfig.class, MongoSchema.class})
class MongoSchemaTest {

    @Autowired
    MongoTemplate mongoTemplate;

    @Autowired
    ParticipantRepository participantRepository;

    @Autowired
    MongoSchema mongoSchema;

    @Test
    void polls와_participants_컬렉션이_있다() {
        assertThat(mongoTemplate.collectionExists(Poll.class)).isTrue();
        assertThat(mongoTemplate.collectionExists(Participant.class)).isTrue();
    }

    @Test
    void 컬렉션과_인덱스가_이미_있어도_다시_실행할_수_있다() {
        mongoSchema.afterSingletonsInstantiated();

        assertThat(mongoTemplate.collectionExists(Poll.class)).isTrue();
        assertThat(mongoTemplate.collectionExists(Participant.class)).isTrue();
    }

    @Test
    void participants에_pollId_name_유니크_인덱스가_있다() {
        IndexInfo index = mongoTemplate.indexOps(Participant.class).getIndexInfo().stream()
                .filter(info -> info.getName().equals(MongoSchema.PARTICIPANT_POLL_ID_NAME))
                .findFirst()
                .orElseThrow();

        assertThat(index.isUnique()).isTrue();
        assertThat(index.getIndexFields()).containsExactly(
                IndexField.create("pollId", Direction.ASC),
                IndexField.create("name", Direction.ASC));
    }

    @Test
    void 같은_투표에_같은_이름이면_DuplicateKeyException이다() {
        PollId pollId = PollId.generate();
        participantRepository.insert(participant(pollId, "B"));

        assertThatThrownBy(() -> participantRepository.insert(participant(pollId, "B")))
                .isInstanceOf(DuplicateKeyException.class);
        assertThat(participantRepository.findByPollIdOrderByCreatedAtAsc(pollId)).hasSize(1);
    }

    @Test
    void 다른_투표면_같은_이름도_저장된다() {
        PollId pollId = PollId.generate();
        PollId otherPollId = PollId.generate();
        participantRepository.insert(participant(pollId, "B"));

        participantRepository.insert(participant(otherPollId, "B"));

        assertThat(participantRepository.findByPollIdOrderByCreatedAtAsc(otherPollId)).hasSize(1);
    }

    private static Participant participant(PollId pollId, String name) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        return new Participant(
                ParticipantId.generate(),
                pollId,
                name,
                new TokenHash("sha256-hash"),
                new PinHash("$2a$10$hash"),
                now,
                now,
                List.of(new Answer(new PollOptionId(1), Level.GREAT, null)));
    }
}
