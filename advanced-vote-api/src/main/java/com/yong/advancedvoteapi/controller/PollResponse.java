package com.yong.advancedvoteapi.controller;

import com.yong.advancedvoteapi.domain.Poll;

import java.time.LocalDate;
import java.util.List;

record PollResponse(String id, String title, String description, List<LocalDate> candidateDates) {

    static PollResponse from(Poll poll) {
        return new PollResponse(poll.getId(), poll.getTitle(), poll.getDescription(), poll.getCandidateDates());
    }
}
