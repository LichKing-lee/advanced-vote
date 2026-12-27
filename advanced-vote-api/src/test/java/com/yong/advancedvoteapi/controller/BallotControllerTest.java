package com.yong.advancedvoteapi.controller;

import com.jayway.jsonpath.JsonPath;
import com.yong.advancedvoteapi.domain.Ballot;
import com.yong.advancedvoteapi.domain.Poll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@SpringBootTest(properties = "spring.docker.compose.skip.in-tests=false")
@AutoConfigureMockMvc
class BallotControllerTest {

    private static final LocalDate JAN_1 = LocalDate.of(2027, 1, 1);
    private static final LocalDate JAN_3 = LocalDate.of(2027, 1, 3);

    @Autowired
    private MockMvcTester mockMvc;

    @Autowired
    private MongoTemplate mongoTemplate;

    private final List<Poll> savedPolls = new ArrayList<>();

    @AfterEach
    void removeSavedPollsAndBallots() {
        savedPolls.forEach(poll -> {
            mongoTemplate.remove(query(where("pollId").is(poll.getId())), Ballot.class);
            mongoTemplate.remove(poll);
        });
    }

    @Test
    void 응답을_저장하고_id만_돌려준다() throws Exception {
        Poll poll = savePoll(JAN_1, JAN_3);

        MvcTestResult result = submit(poll.getId(), """
                {
                  "participantName": "민수",
                  "pin": "0123",
                  "firstChoiceDates": ["2027-01-01"],
                  "secondChoiceDates": ["2027-01-03"]
                }
                """);

        assertThat(result).hasStatus(HttpStatus.CREATED);
        Map<String, String> body = JsonPath.read(result.getResponse().getContentAsString(), "$");
        assertThat(body).containsOnlyKeys("id");
        Ballot ballot = mongoTemplate.findById(body.get("id"), Ballot.class);
        assertThat(ballot).isNotNull();
        assertThat(ballot.getPollId()).isEqualTo(poll.getId());
        assertThat(ballot.getParticipantName()).isEqualTo("민수");
        assertThat(ballot.matchesPin("0123")).isTrue();
        assertThat(ballot.getFirstChoiceDates()).containsExactly(JAN_1);
        assertThat(ballot.getSecondChoiceDates()).containsExactly(JAN_3);
    }

    @Test
    void 날짜를_고르지_않아도_제출할_수_있다() {
        Poll poll = savePoll(JAN_1);

        assertThat(submitWithoutDates(poll, "민수")).hasStatus(HttpStatus.CREATED);
    }

    @Test
    void 한_투표에_같은_이름으로_다시_제출할_수_없다() {
        Poll poll = savePoll(JAN_1);
        assertThat(submitWithoutDates(poll, "민수")).hasStatus(HttpStatus.CREATED);

        MvcTestResult result = submitWithoutDates(poll, " 민수 ");

        assertBadRequest(result, "이미 사용 중인 이름입니다. 다른 이름을 입력해 주세요.");
        assertThat(mongoTemplate.count(query(where("pollId").is(poll.getId())), Ballot.class)).isEqualTo(1);
    }

    @Test
    void 다른_투표에는_같은_이름으로_제출할_수_있다() {
        Poll poll = savePoll(JAN_1);
        Poll otherPoll = savePoll(JAN_1);

        assertThat(submitWithoutDates(poll, "민수")).hasStatus(HttpStatus.CREATED);
        assertThat(submitWithoutDates(otherPoll, "민수")).hasStatus(HttpStatus.CREATED);
    }

    @Test
    void 없는_투표에는_제출할_수_없다() {
        MvcTestResult result = submit("000000000000000000000000", """
                {"participantName": "민수", "pin": "0123", "firstChoiceDates": [], "secondChoiceDates": []}
                """);

        assertBadRequest(result, "투표를 찾을 수 없습니다.");
    }

    @Test
    void 날짜_목록에_null이_있으면_400과_안내_메시지를_돌려준다() {
        Poll poll = savePoll(JAN_1);

        MvcTestResult result = submit(poll.getId(), """
                {"participantName": "민수", "pin": "0123", "firstChoiceDates": [null], "secondChoiceDates": []}
                """);

        assertBadRequest(result, "고른 날짜에 빈 값이 있을 수 없습니다.");
    }

    @Test
    void 이름과_PIN이_맞으면_날짜를_수정한다() {
        Poll poll = savePoll(JAN_1, JAN_3);
        Ballot ballot = saveBallot(poll, "민수", "0123", Set.of(JAN_1), Set.of(JAN_3));

        MvcTestResult result = edit(poll.getId(), """
                {"participantName": " 민수 ", "pin": "0123", "firstChoiceDates": ["2027-01-03"], "secondChoiceDates": []}
                """);

        assertThat(result).hasStatus(HttpStatus.NO_CONTENT);
        Ballot edited = mongoTemplate.findById(ballot.getId(), Ballot.class);
        assertThat(edited.getFirstChoiceDates()).containsExactly(JAN_3);
        assertThat(edited.getSecondChoiceDates()).isEmpty();
        assertThat(edited.getParticipantName()).isEqualTo("민수");
        assertThat(edited.matchesPin("0123")).isTrue();
        assertThat(mongoTemplate.count(query(where("pollId").is(poll.getId())), Ballot.class)).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"9999\"", "\"123\"", "null"})
    void PIN이_맞지_않으면_수정할_수_없다(String pin) {
        Poll poll = savePoll(JAN_1, JAN_3);
        Ballot ballot = saveBallot(poll, "민수", "0123", Set.of(JAN_1), Set.of(JAN_3));

        MvcTestResult result = edit(poll.getId(), """
                {"participantName": "민수", "pin": %s, "firstChoiceDates": [], "secondChoiceDates": []}
                """.formatted(pin));

        assertBadRequest(result, "PIN이 맞지 않습니다.");
        assertThat(mongoTemplate.findById(ballot.getId(), Ballot.class)).usingRecursiveComparison().isEqualTo(ballot);
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"지영\"", "\" \"", "null"})
    void 응답이_없는_이름으로는_수정할_수_없다(String participantName) {
        Poll poll = savePoll(JAN_1);
        saveBallot(poll, "민수", "0123", Set.of(JAN_1), Set.of());

        MvcTestResult result = edit(poll.getId(), """
                {"participantName": %s, "pin": "0123", "firstChoiceDates": [], "secondChoiceDates": []}
                """.formatted(participantName));

        assertBadRequest(result, "응답을 찾을 수 없습니다. 이름을 확인해 주세요.");
    }

    @Test
    void 없는_투표의_응답은_수정할_수_없다() {
        MvcTestResult result = edit("000000000000000000000000", """
                {"participantName": "민수", "pin": "0123", "firstChoiceDates": [], "secondChoiceDates": []}
                """);

        assertBadRequest(result, "투표를 찾을 수 없습니다.");
    }

    private Poll savePoll(LocalDate... candidateDates) {
        Poll poll = mongoTemplate.save(Poll.create("신년 모임", null, "5678", Set.of(candidateDates)));
        savedPolls.add(poll);
        return poll;
    }

    private Ballot saveBallot(Poll poll, String participantName, String pin, Set<LocalDate> firstChoiceDates, Set<LocalDate> secondChoiceDates) {
        return mongoTemplate.save(Ballot.create(poll, participantName, pin, firstChoiceDates, secondChoiceDates));
    }

    private MvcTestResult submitWithoutDates(Poll poll, String participantName) {
        return submit(poll.getId(), """
                {"participantName": "%s", "pin": "0123", "firstChoiceDates": [], "secondChoiceDates": []}
                """.formatted(participantName));
    }

    private MvcTestResult submit(String pollId, String content) {
        return mockMvc.post().uri("/polls/{pollId}/ballots", pollId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(content)
                .exchange();
    }

    private MvcTestResult edit(String pollId, String content) {
        return mockMvc.put().uri("/polls/{pollId}/ballots", pollId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(content)
                .exchange();
    }

    private void assertBadRequest(MvcTestResult result, String message) {
        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(result).bodyJson().isStrictlyEqualTo("""
                {"code": "ERROR", "message": "%s"}
                """.formatted(message));
    }
}
