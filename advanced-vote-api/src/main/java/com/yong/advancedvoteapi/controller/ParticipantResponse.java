package com.yong.advancedvoteapi.controller;

import com.yong.advancedvoteapi.domain.Ballot;

import java.time.LocalDate;
import java.util.List;

record ParticipantResponse(String name, List<LocalDate> firstChoiceDates, List<LocalDate> secondChoiceDates) {

    static ParticipantResponse from(Ballot ballot) {
        return new ParticipantResponse(ballot.getParticipantName(), ballot.getFirstChoiceDates(), ballot.getSecondChoiceDates());
    }
}
