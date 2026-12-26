package com.yong.advancedvoteapi.domain;

import lombok.AccessLevel;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@Getter
@Document("ballots")
public class Ballot {

    @Id
    private String id;
    private final String pollId;
    private final String participantName;
    @Getter(AccessLevel.NONE)
    private final Pin pin;
    private final List<LocalDate> firstChoiceDates;
    private final List<LocalDate> secondChoiceDates;

    private Ballot(String id, String pollId, String participantName, Pin pin, List<LocalDate> firstChoiceDates, List<LocalDate> secondChoiceDates) {
        this.id = id;
        this.pollId = pollId;
        this.participantName = participantName;
        this.pin = pin;
        this.firstChoiceDates = firstChoiceDates;
        this.secondChoiceDates = secondChoiceDates;
    }

    public static Ballot create(Poll poll, String participantName, String plainPin, Set<LocalDate> firstChoiceDates, Set<LocalDate> secondChoiceDates) {
        if (participantName == null || participantName.isBlank()) {
            throw InvalidBallotException.blankParticipantName();
        }
        if (firstChoiceDates == null || secondChoiceDates == null) {
            throw InvalidBallotException.missingChoiceDates();
        }
        if (!Collections.disjoint(firstChoiceDates, secondChoiceDates)) {
            throw InvalidBallotException.duplicateChoiceDate();
        }
        if (!poll.getCandidateDates().containsAll(firstChoiceDates) || !poll.getCandidateDates().containsAll(secondChoiceDates)) {
            throw InvalidBallotException.notCandidateDate();
        }
        return new Ballot(null, poll.getId(), participantName.strip(), Pin.fromPlain(plainPin),
                List.copyOf(new TreeSet<>(firstChoiceDates)), List.copyOf(new TreeSet<>(secondChoiceDates)));
    }

    public boolean matchesPin(String plainPin) {
        return pin.matches(plainPin);
    }
}
