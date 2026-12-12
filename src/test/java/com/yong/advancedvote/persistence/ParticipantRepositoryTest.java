package com.yong.advancedvote.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.yong.advancedvote.domain.Answer;
import com.yong.advancedvote.domain.Level;
import com.yong.advancedvote.domain.Participant;
import com.yong.advancedvote.domain.ParticipantId;
import com.yong.advancedvote.domain.PinHash;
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

/**
 * {@link ParticipantRepository} 테스트. 로컬 MongoDB가 필요하다 (docker compose up -d).
 * 다른 테스트의 데이터와 섞이지 않도록 투표 id를 무작위로 만든다 ({@link PollId#generate()}).
 */
@DataMongoTest
@Import(MongoConfig.class)
class ParticipantRepositoryTest {

    @Autowired
    ParticipantRepository participantRepository;

    @Test
    void 투표의_참여자만_참여_순서대로_읽는다() {
        PollId pollId = PollId.generate();
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Participant later = participant(pollId, "A", now.plusSeconds(10));
        Participant earlier = participant(pollId, "B", now);
        participantRepository.insert(later);
        participantRepository.insert(earlier);
        participantRepository.insert(participant(PollId.generate(), "C", now));

        List<Participant> found = participantRepository.findByPollIdOrderByCreatedAtAsc(pollId);

        assertThat(found).containsExactly(earlier, later);
    }

    @Test
    void 참여자가_없으면_빈_목록이다() {
        assertThat(participantRepository.findByPollIdOrderByCreatedAtAsc(PollId.generate())).isEmpty();
    }

    /** MongoDB는 시각을 밀리초까지만 저장하므로, 넘기는 시각은 밀리초로 자른 값이어야 한다. */
    private static Participant participant(PollId pollId, String name, Instant createdAt) {
        return new Participant(
                ParticipantId.generate(),
                pollId,
                name,
                new TokenHash("sha256-hash"),
                new PinHash("$2a$10$hash"),
                createdAt,
                createdAt,
                List.of(new Answer(new PollOptionId("o1"), null, "출장"), new Answer(new PollOptionId("o2"), Level.IF_NEEDED, "약속 옮기면 가능")));
    }
}
