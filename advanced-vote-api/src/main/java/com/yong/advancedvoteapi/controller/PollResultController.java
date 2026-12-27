package com.yong.advancedvoteapi.controller;

import com.yong.advancedvoteapi.domain.Ballot;
import com.yong.advancedvoteapi.domain.DateRank;
import com.yong.advancedvoteapi.domain.Poll;
import com.yong.advancedvoteapi.domain.PollNotFoundException;
import com.yong.advancedvoteapi.repository.BallotRepository;
import com.yong.advancedvoteapi.repository.PollRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
class PollResultController {

    private final PollRepository pollRepository;
    private final BallotRepository ballotRepository;

    @GetMapping("/polls/{id}/result")
    PollResultResponse get(@PathVariable String id) {
        Poll poll = pollRepository.findById(id).orElseThrow(() -> new PollNotFoundException(id));
        List<Ballot> ballots = ballotRepository.findAllByPollIdOrderByParticipantName(id);
        List<DateRank> dateRanks = poll.rankDates(ballots);
        return PollResultResponse.of(dateRanks, ballots);
    }
}
