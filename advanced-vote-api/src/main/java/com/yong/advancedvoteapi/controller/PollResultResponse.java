package com.yong.advancedvoteapi.controller;

import com.yong.advancedvoteapi.domain.Ballot;
import com.yong.advancedvoteapi.domain.DateRank;

import java.util.List;

record PollResultResponse(int participantCount, List<DateRankResponse> dates, List<ParticipantResponse> participants) {

    static PollResultResponse of(List<DateRank> dateRanks, List<Ballot> ballots) {
        return new PollResultResponse(
                ballots.size(),
                dateRanks.stream().map(DateRankResponse::from).toList(),
                ballots.stream().map(ParticipantResponse::from).toList());
    }
}
