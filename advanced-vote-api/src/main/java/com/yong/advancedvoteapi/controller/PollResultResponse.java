package com.yong.advancedvoteapi.controller;

import com.yong.advancedvoteapi.domain.Ballot;
import com.yong.advancedvoteapi.domain.Poll;

import java.util.List;

record PollResultResponse(int participantCount, List<DateRankResponse> dates, List<ParticipantResponse> participants) {

    static PollResultResponse of(Poll poll, List<Ballot> ballots) {
        return new PollResultResponse(
                ballots.size(),
                poll.rankDates(ballots).stream().map(DateRankResponse::from).toList(),
                ballots.stream().map(ParticipantResponse::from).toList());
    }
}
