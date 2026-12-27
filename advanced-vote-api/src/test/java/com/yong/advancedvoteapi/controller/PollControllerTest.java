package com.yong.advancedvoteapi.controller;

import com.jayway.jsonpath.JsonPath;
import com.yong.advancedvoteapi.domain.Poll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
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

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.docker.compose.skip.in-tests=false")
@AutoConfigureMockMvc
class PollControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @Autowired
    private MongoTemplate mongoTemplate;

    private final List<Poll> savedPolls = new ArrayList<>();

    @AfterEach
    void removeSavedPolls() {
        savedPolls.forEach(mongoTemplate::remove);
    }

    @Test
    void 투표를_만들어_저장하고_id만_돌려준다() throws Exception {
        MvcTestResult result = createPoll("""
                {
                  "title": "신년 모임",
                  "description": "강남역 근처",
                  "pin": "0123",
                  "candidateDates": ["2027-01-03", "2027-01-01"]
                }
                """);

        assertThat(result).hasStatus(HttpStatus.CREATED);
        Map<String, String> body = JsonPath.read(result.getResponse().getContentAsString(), "$");
        Poll poll = mongoTemplate.findById(body.get("id"), Poll.class);
        assertThat(poll).isNotNull();
        savedPolls.add(poll);

        assertThat(body).containsOnlyKeys("id");
        assertThat(poll.getTitle()).isEqualTo("신년 모임");
        assertThat(poll.getDescription()).isEqualTo("강남역 근처");
        assertThat(poll.matchesPin("0123")).isTrue();
        assertThat(poll.getCandidateDates()).containsExactly(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 3));
    }

    @Test
    void 제목이_비어_있으면_400과_안내_메시지를_돌려준다() {
        MvcTestResult result = createPoll("""
                {"title": " ", "pin": "0123", "candidateDates": ["2027-01-01"]}
                """);

        assertBadRequest(result, "투표 제목은 비어 있을 수 없습니다.");
    }

    @Test
    void 잘못_입력한_PIN을_응답에_노출하지_않는다() {
        MvcTestResult result = createPoll("""
                {"title": "신년 모임", "pin": "01234", "candidateDates": ["2027-01-01"]}
                """);

        assertBadRequest(result, "PIN은 숫자 4자리여야 합니다.");
    }

    @Test
    void 없는_날짜를_보내면_400과_안내_메시지를_돌려준다() {
        MvcTestResult result = createPoll("""
                {"title": "신년 모임", "pin": "0123", "candidateDates": ["2027-02-30"]}
                """);

        assertBadRequest(result, "요청 형식이 올바르지 않습니다.");
    }

    private MvcTestResult createPoll(String content) {
        return mockMvc.post().uri("/polls")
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
