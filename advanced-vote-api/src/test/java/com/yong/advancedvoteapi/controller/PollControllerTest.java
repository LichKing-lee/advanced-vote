package com.yong.advancedvoteapi.controller;

import com.jayway.jsonpath.JsonPath;
import com.yong.advancedvote.core.exception.AdvancedVoteException;
import com.yong.advancedvote.core.exception.ErrorCode;
import com.yong.advancedvote.core.exception.LogLevel;
import com.yong.advancedvoteapi.domain.Poll;
import com.yong.advancedvoteapi.repository.PollRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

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

        assertError(result, HttpStatus.BAD_REQUEST, "투표 제목은 비어 있을 수 없습니다.");
    }

    @Test
    void 잘못_입력한_PIN을_응답에_노출하지_않는다() {
        MvcTestResult result = createPoll("""
                {"title": "신년 모임", "pin": "01234", "candidateDates": ["2027-01-01"]}
                """);

        assertError(result, HttpStatus.BAD_REQUEST, "PIN은 숫자 4자리여야 합니다.");
    }

    @Test
    void 없는_날짜를_보내면_400을_돌려준다() {
        MvcTestResult result = createPoll("""
                {"title": "신년 모임", "pin": "0123", "candidateDates": ["2027-02-30"]}
                """);

        assertError(result, HttpStatus.BAD_REQUEST, "에러가 발생했습니다.");
    }

    @Test
    void 투표를_조회한다() {
        Poll poll = mongoTemplate.save(Poll.create("신년 모임", "강남역 근처", "0123", Set.of(LocalDate.of(2027, 1, 3), LocalDate.of(2027, 1, 1))));
        savedPolls.add(poll);

        MvcTestResult result = mockMvc.get().uri("/polls/{id}", poll.getId()).exchange();

        assertThat(result).hasStatus(HttpStatus.OK);
        assertThat(result).bodyJson().isStrictlyEqualTo("""
                {
                  "id": "%s",
                  "title": "신년 모임",
                  "description": "강남역 근처",
                  "candidateDates": ["2027-01-01", "2027-01-03"]
                }
                """.formatted(poll.getId()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"000000000000000000000000", "6b2f54"})
    void 없는_투표를_조회하면_400을_돌려준다(String id) {
        MvcTestResult result = mockMvc.get().uri("/polls/{id}", id).exchange();

        assertError(result, HttpStatus.BAD_REQUEST, "투표를 찾을 수 없습니다.");
    }

    @Test
    void 지원하지_않는_메서드로_요청하면_405를_돌려준다() {
        MvcTestResult result = mockMvc.get().uri("/polls").exchange();

        assertError(result, HttpStatus.METHOD_NOT_ALLOWED, "에러가 발생했습니다.");
    }

    @Test
    void 예상하지_못한_오류는_500을_돌려주고_내용을_노출하지_않는다() {
        MvcTestResult result = createPollFailingWith(new IllegalStateException("DB 접속 정보"));

        assertError(result, HttpStatus.INTERNAL_SERVER_ERROR, "에러가 발생했습니다.");
    }

    @Test
    void 클라이언트_잘못이_아닌_AdvancedVoteException은_500을_돌려준다() {
        MvcTestResult result = createPollFailingWith(
                new AdvancedVoteException(ErrorCode.DEFAULT, "잠시 후 다시 시도해 주세요.", LogLevel.ERROR, "DB 접속 정보") {
                });

        assertError(result, HttpStatus.INTERNAL_SERVER_ERROR, "잠시 후 다시 시도해 주세요.");
    }

    private MvcTestResult createPollFailingWith(RuntimeException exception) {
        PollRepository failingRepository = mock(PollRepository.class);
        given(failingRepository.save(any())).willThrow(exception);
        MockMvcTester failingMockMvc = MockMvcTester.of(List.of(new PollController(failingRepository)),
                builder -> builder.setControllerAdvice(new ApiExceptionHandler()).build());

        return createPoll(failingMockMvc, """
                {"title": "신년 모임", "pin": "0123", "candidateDates": ["2027-01-01"]}
                """);
    }

    private MvcTestResult createPoll(String content) {
        return createPoll(mockMvc, content);
    }

    private MvcTestResult createPoll(MockMvcTester mockMvc, String content) {
        return mockMvc.post().uri("/polls")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content)
                .exchange();
    }

    private void assertError(MvcTestResult result, HttpStatus status, String message) {
        assertThat(result).hasStatus(status);
        assertThat(result).bodyJson().isStrictlyEqualTo("""
                {"code": "ERROR", "message": "%s"}
                """.formatted(message));
    }
}
