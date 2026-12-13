package com.yong.advancedvote.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yong.advancedvote.domain.Poll;
import com.yong.advancedvote.domain.PollId;
import com.yong.advancedvote.domain.PollOption;
import com.yong.advancedvote.domain.PollOptionId;
import com.yong.advancedvote.domain.PollStatus;
import com.yong.advancedvote.domain.exception.ErrorCode;
import com.yong.advancedvote.domain.exception.InvalidInputException;
import com.yong.advancedvote.domain.exception.UnexpectedException;
import com.yong.advancedvote.persistence.MongoConfig;
import com.yong.advancedvote.persistence.PollRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;

@DataMongoTest
@Import({MongoConfig.class, PollService.class, PollServiceTest.FixedClock.class})
class PollServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-13T10:30:45.123Z");

    @Autowired
    PollService pollService;

    @Autowired
    PollRepository pollRepository;

    @Test
    void 투표를_저장하고_id와_평문_관리_토큰을_돌려준다() {
        PollCreation creation = pollService.create("송년회", "강남역", List.of("12/1", "12/2"), null);

        Poll saved = pollRepository.findById(creation.pollId()).orElseThrow();
        assertThat(saved.title()).isEqualTo("송년회");
        assertThat(saved.description()).isEqualTo("강남역");
        assertThat(saved.status()).isEqualTo(PollStatus.OPEN);
        assertThat(saved.options()).containsExactly(
                new PollOption(new PollOptionId(1), "12/1"), new PollOption(new PollOptionId(2), "12/2"));
        assertThat(saved.createdAt()).isEqualTo(NOW);
        assertThat(saved.updatedAt()).isEqualTo(NOW);
    }

    @Test
    void DB에는_관리_토큰의_해시만_저장한다() {
        PollCreation creation = pollService.create("송년회", null, List.of("12/1", "12/2"), null);

        Poll saved = pollRepository.findById(creation.pollId()).orElseThrow();
        assertThat(saved.adminTokenHash()).isEqualTo(creation.adminToken().hash());
        assertThat(saved.adminTokenHash().value()).isNotEqualTo(creation.adminToken().value());
    }

    @Test
    void 만들_때마다_다른_id와_토큰이다() {
        PollCreation first = pollService.create("송년회", null, List.of("12/1", "12/2"), null);
        PollCreation second = pollService.create("송년회", null, List.of("12/1", "12/2"), null);

        assertThat(first.pollId()).isNotEqualTo(second.pollId());
        assertThat(first.adminToken()).isNotEqualTo(second.adminToken());
    }

    @Test
    void 입력이_틀리면_저장하지_않는다() {
        RecordingRepository repository = new RecordingRepository();
        PollService service = new PollService(repository, Clock.fixed(NOW, ZoneOffset.UTC));

        assertThatThrownBy(() -> service.create("", null, List.of("12/1", "12/2"), null))
                .isInstanceOf(InvalidInputException.class);
        assertThat(repository.inserted).isEmpty();
    }

    @Test
    void id가_충돌하면_UnexpectedException으로_감싼다() {
        DuplicateKeyException duplicate = new DuplicateKeyException("E11000");
        PollRepository repository = new RecordingRepository() {
            @Override
            public Poll insert(Poll poll) {
                throw duplicate;
            }
        };
        PollService service = new PollService(repository, Clock.fixed(NOW, ZoneOffset.UTC));

        assertThatThrownBy(() -> service.create("송년회", null, List.of("12/1", "12/2"), null))
                .isInstanceOf(UnexpectedException.class)
                .hasCause(duplicate)
                .extracting("errorCode", "userMessage")
                .containsExactly(new ErrorCode("ERROR"), "에러가 발생했습니다.");
    }

    @TestConfiguration
    static class FixedClock {

        @Bean
        Clock clock() {
            return Clock.fixed(NOW, ZoneOffset.UTC);
        }
    }

    private static class RecordingRepository implements PollRepository {

        final List<Poll> inserted = new ArrayList<>();

        @Override
        public Poll insert(Poll poll) {
            inserted.add(poll);
            return poll;
        }

        @Override
        public Optional<Poll> findById(PollId id) {
            return Optional.empty();
        }
    }
}
