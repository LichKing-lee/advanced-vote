package com.yong.advancedvoteapi.controller;

import com.yong.advancedvoteapi.domain.Ballot;
import com.yong.advancedvoteapi.domain.Poll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.docker.compose.skip.in-tests=false")
@AutoConfigureMockMvc
class PollResultControllerTest {

    private static final LocalDate JAN_1 = LocalDate.of(2027, 1, 1);
    private static final LocalDate JAN_3 = LocalDate.of(2027, 1, 3);

    @Autowired
    private MockMvcTester mockMvc;

    @Autowired
    private MongoTemplate mongoTemplate;

    private final List<Object> savedDocuments = new ArrayList<>();

    @AfterEach
    void removeSavedDocuments() {
        savedDocuments.forEach(mongoTemplate::remove);
    }

    @Test
    void 날짜는_추천순으로_참여자는_이름순으로_보여준다() {
        Poll poll = savePoll(JAN_1, JAN_3);
        saveBallot(poll, "지영", Set.of(JAN_3), Set.of());
        saveBallot(poll, "민수", Set.of(JAN_1), Set.of(JAN_3));

        MvcTestResult result = getResult(poll.getId());

        assertThat(result).hasStatus(HttpStatus.OK);
        assertThat(result).bodyJson().isStrictlyEqualTo("""
                {
                  "participantCount": 2,
                  "dates": [
                    {"rank": 1, "date": "2027-01-03", "availableCount": 2, "firstChoiceCount": 1, "secondChoiceCount": 1},
                    {"rank": 2, "date": "2027-01-01", "availableCount": 1, "firstChoiceCount": 1, "secondChoiceCount": 0}
                  ],
                  "participants": [
                    {"name": "민수", "firstChoiceDates": ["2027-01-01"], "secondChoiceDates": ["2027-01-03"]},
                    {"name": "지영", "firstChoiceDates": ["2027-01-03"], "secondChoiceDates": []}
                  ]
                }
                """);
    }

    @Test
    void 다른_투표의_응답은_포함하지_않는다() {
        Poll poll = savePoll(JAN_1);
        Poll otherPoll = savePoll(JAN_1);
        saveBallot(otherPoll, "민수", Set.of(JAN_1), Set.of());

        MvcTestResult result = getResult(poll.getId());

        assertThat(result).hasStatus(HttpStatus.OK);
        assertThat(result).bodyJson().isStrictlyEqualTo("""
                {
                  "participantCount": 0,
                  "dates": [
                    {"rank": 1, "date": "2027-01-01", "availableCount": 0, "firstChoiceCount": 0, "secondChoiceCount": 0}
                  ],
                  "participants": []
                }
                """);
    }

    @Test
    void 없는_투표의_결과를_조회하면_400을_돌려준다() {
        MvcTestResult result = getResult("000000000000000000000000");

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(result).bodyJson().isStrictlyEqualTo("""
                {"code": "ERROR", "message": "투표를 찾을 수 없습니다."}
                """);
    }

    private Poll savePoll(LocalDate... candidateDates) {
        return save(Poll.create("신년 모임", null, "5678", Set.of(candidateDates)));
    }

    private void saveBallot(Poll poll, String participantName, Set<LocalDate> firstChoiceDates, Set<LocalDate> secondChoiceDates) {
        save(Ballot.create(poll, participantName, "0123", firstChoiceDates, secondChoiceDates));
    }

    private <T> T save(T document) {
        T saved = mongoTemplate.save(document);
        savedDocuments.add(saved);
        return saved;
    }

    private MvcTestResult getResult(String pollId) {
        return mockMvc.get().uri("/polls/{id}/result", pollId).exchange();
    }
}
