package com.yong.advancedvote.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yong.advancedvote.domain.Poll;
import com.yong.advancedvote.domain.PollOption;
import com.yong.advancedvote.domain.PollStatus;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;

/**
 * {@link PollRepository} 테스트. 로컬 MongoDB가 필요하다 (docker compose up -d).
 * {@link org.springframework.data.repository.Repository}에 선언만 한 {@code insert}가 기본 구현으로 연결되는지 확인한다.
 */
@DataMongoTest
@Import(MongoConfig.class)
class PollRepositoryTest {

    @Autowired
    PollRepository pollRepository;

    @Test
    void insert한_투표를_id로_읽는다() {
        Poll poll = poll(UUID.randomUUID().toString(), "12월 송년회 날짜");

        pollRepository.insert(poll);

        assertThat(pollRepository.findById(poll.id())).contains(poll);
    }

    @Test
    void 같은_id로_다시_insert하면_DuplicateKeyException이고_기존_다큐먼트는_그대로다() {
        String id = UUID.randomUUID().toString();
        Poll original = poll(id, "원래 제목");
        pollRepository.insert(original);

        assertThatThrownBy(() -> pollRepository.insert(poll(id, "덮어쓰려는 제목")))
                .isInstanceOf(DuplicateKeyException.class);
        assertThat(pollRepository.findById(id)).contains(original);
    }

    @Test
    void 없는_id는_빈_값이다() {
        assertThat(pollRepository.findById(UUID.randomUUID().toString())).isEmpty();
    }

    /** MongoDB는 시각을 밀리초까지만 저장하므로, 비교할 수 있게 밀리초로 자른다. */
    private static Poll poll(String id, String title) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        return new Poll(
                id,
                title,
                "저녁 7시 강남역 근처",
                "sha256-hash",
                PollStatus.OPEN,
                now.plus(3, ChronoUnit.DAYS),
                0,
                now,
                now,
                List.of(new PollOption("o1", "12/1", 0), new PollOption("o2", "12/2", 1)));
    }
}
