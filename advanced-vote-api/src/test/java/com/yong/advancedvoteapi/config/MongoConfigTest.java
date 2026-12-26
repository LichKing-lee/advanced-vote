package com.yong.advancedvoteapi.config;

import com.yong.advancedvoteapi.domain.Ballot;
import com.yong.advancedvoteapi.domain.Poll;
import org.bson.Document;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest(properties = "spring.docker.compose.skip.in-tests=false")
@Import(MongoConfig.class)
class MongoConfigTest {

    private static final LocalDate JAN_1 = LocalDate.of(2027, 1, 1);
    private static final LocalDate JAN_3 = LocalDate.of(2027, 1, 3);

    @Autowired
    private MongoTemplate mongoTemplate;

    private final List<Object> savedDocuments = new ArrayList<>();

    @AfterEach
    void removeSavedDocuments() {
        savedDocuments.forEach(mongoTemplate::remove);
    }

    @Test
    void 투표를_저장하고_다시_읽는다() {
        Poll saved = save(Poll.create("신년 모임", "강남역 근처", "0123", Set.of(JAN_1, JAN_3)));

        Poll found = mongoTemplate.findById(saved.getId(), Poll.class);

        assertThat(found).usingRecursiveComparison().isEqualTo(saved);
        assertThat(found.getCandidateDates()).containsExactly(JAN_1, JAN_3);
        assertThat(found.matchesPin("0123")).isTrue();
        assertThat(found.matchesPin("9999")).isFalse();
    }

    @Test
    void 응답을_저장하고_다시_읽는다() {
        Poll poll = save(Poll.create("신년 모임", null, "0123", Set.of(JAN_1, JAN_3)));
        Ballot saved = save(Ballot.create(poll, "민수", "0123", Set.of(JAN_1), Set.of(JAN_3)));

        Ballot found = mongoTemplate.findById(saved.getId(), Ballot.class);

        assertThat(found).usingRecursiveComparison().isEqualTo(saved);
        assertThat(found.getPollId()).isEqualTo(poll.getId());
        assertThat(found.matchesPin("0123")).isTrue();
        assertThat(found.matchesPin("9999")).isFalse();
    }

    @Test
    void 투표의_후보_날짜를_문자열로_저장한다() {
        Poll saved = save(Poll.create("신년 모임", null, "0123", Set.of(JAN_1, JAN_3)));

        Document document = mongoTemplate.findById(saved.getId(), Document.class, "polls");

        assertThat(document.getList("candidateDates", Object.class)).containsExactly("2027-01-01", "2027-01-03");
    }

    @Test
    void 응답의_날짜를_문자열로_저장한다() {
        Poll poll = save(Poll.create("신년 모임", null, "0123", Set.of(JAN_1, JAN_3)));
        Ballot saved = save(Ballot.create(poll, "민수", "0123", Set.of(JAN_1), Set.of(JAN_3)));

        Document document = mongoTemplate.findById(saved.getId(), Document.class, "ballots");

        assertThat(document.getList("firstChoiceDates", Object.class)).containsExactly("2027-01-01");
        assertThat(document.getList("secondChoiceDates", Object.class)).containsExactly("2027-01-03");
    }

    private <T> T save(T document) {
        T saved = mongoTemplate.save(document);
        savedDocuments.add(saved);
        return saved;
    }
}
