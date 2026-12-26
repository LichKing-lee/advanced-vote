package com.yong.advancedvoteapi.controller;

import com.jayway.jsonpath.JsonPath;
import com.yong.advancedvoteapi.domain.Poll;
import com.yong.advancedvoteapi.repository.PollRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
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
    private PollRepository pollRepository;

    private final List<String> createdPollIds = new ArrayList<>();

    @AfterEach
    void removeCreatedPolls() {
        pollRepository.deleteAllById(createdPollIds);
    }

    @Test
    void 투표를_만들어_저장하고_id만_돌려준다() throws Exception {
        MvcTestResult result = mockMvc.post().uri("/polls")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "title": "신년 모임",
                          "description": "강남역 근처",
                          "pin": "0123",
                          "candidateDates": ["2027-01-03", "2027-01-01"]
                        }
                        """)
                .exchange();

        assertThat(result).hasStatus(HttpStatus.CREATED);
        Map<String, String> body = JsonPath.read(result.getResponse().getContentAsString(), "$");
        String id = body.get("id");
        createdPollIds.add(id);
        assertThat(body).containsOnlyKeys("id");

        Poll poll = pollRepository.findById(id).orElseThrow();
        assertThat(poll.getTitle()).isEqualTo("신년 모임");
        assertThat(poll.getDescription()).isEqualTo("강남역 근처");
        assertThat(poll.matchesPin("0123")).isTrue();
        assertThat(poll.getCandidateDates()).containsExactly(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 3));
    }
}
