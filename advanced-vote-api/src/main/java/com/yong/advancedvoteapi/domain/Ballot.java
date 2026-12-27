package com.yong.advancedvoteapi.domain;

import lombok.AccessLevel;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

@Getter
@Document("ballots")
@CompoundIndex(name = "pollId_participantName", def = "{'pollId': 1, 'participantName': 1}", unique = true)
public class Ballot {

    private static final int MAX_PARTICIPANT_NAME_LENGTH = 20;

    @Id
    private String id;
    private final String pollId;
    private final String participantName;
    @Getter(AccessLevel.NONE)
    private final Pin pin;
    private List<LocalDate> firstChoiceDates;
    private List<LocalDate> secondChoiceDates;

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
        String strippedName = participantName.strip();
        if (strippedName.codePointCount(0, strippedName.length()) > MAX_PARTICIPANT_NAME_LENGTH) {
            throw InvalidBallotException.participantNameTooLong(MAX_PARTICIPANT_NAME_LENGTH);
        }
        validateChoiceDates(poll, firstChoiceDates, secondChoiceDates);
        return new Ballot(null, poll.getId(), strippedName, Pin.fromPlain(plainPin),
                sort(firstChoiceDates), sort(secondChoiceDates));
    }

    public boolean matchesPin(String plainPin) {
        return pin.matches(plainPin);
    }

    public void changeDates(Poll poll, Set<LocalDate> firstChoiceDates, Set<LocalDate> secondChoiceDates) {
        validateChoiceDates(poll, firstChoiceDates, secondChoiceDates);
        this.firstChoiceDates = sort(firstChoiceDates);
        this.secondChoiceDates = sort(secondChoiceDates);
    }

    private static void validateChoiceDates(Poll poll, Set<LocalDate> firstChoiceDates, Set<LocalDate> secondChoiceDates) {
        if (firstChoiceDates == null || secondChoiceDates == null) {
            throw InvalidBallotException.missingChoiceDates();
        }
        if (Stream.concat(firstChoiceDates.stream(), secondChoiceDates.stream()).anyMatch(Objects::isNull)) {
            throw InvalidBallotException.nullChoiceDate();
        }
        if (!Collections.disjoint(firstChoiceDates, secondChoiceDates)) {
            throw InvalidBallotException.duplicateChoiceDate();
        }
        if (!poll.getCandidateDates().containsAll(firstChoiceDates) || !poll.getCandidateDates().containsAll(secondChoiceDates)) {
            throw InvalidBallotException.notCandidateDate();
        }
    }

    private static List<LocalDate> sort(Set<LocalDate> dates) {
        return List.copyOf(new TreeSet<>(dates));
    }
}
