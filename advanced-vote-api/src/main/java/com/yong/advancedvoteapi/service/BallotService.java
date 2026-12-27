package com.yong.advancedvoteapi.service;

import com.yong.advancedvoteapi.domain.Ballot;
import com.yong.advancedvoteapi.domain.BallotNotFoundException;
import com.yong.advancedvoteapi.domain.DuplicateParticipantNameException;
import com.yong.advancedvoteapi.domain.PinMismatchException;
import com.yong.advancedvoteapi.domain.Poll;
import com.yong.advancedvoteapi.domain.PollNotFoundException;
import com.yong.advancedvoteapi.repository.BallotRepository;
import com.yong.advancedvoteapi.repository.PollRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BallotService {

    private final PollRepository pollRepository;
    private final BallotRepository ballotRepository;

    public Ballot submit(String pollId, String participantName, String plainPin, Set<LocalDate> firstChoiceDates, Set<LocalDate> secondChoiceDates) {
        Poll poll = pollRepository.findById(pollId).orElseThrow(() -> new PollNotFoundException(pollId));
        Ballot ballot = Ballot.create(poll, participantName, plainPin, firstChoiceDates, secondChoiceDates);
        try {
            return ballotRepository.save(ballot);
        } catch (DuplicateKeyException exception) {
            throw new DuplicateParticipantNameException(pollId, ballot.getParticipantName(), exception);
        }
    }

    public void edit(String pollId, String participantName, String plainPin, Set<LocalDate> firstChoiceDates, Set<LocalDate> secondChoiceDates) {
        Poll poll = pollRepository.findById(pollId).orElseThrow(() -> new PollNotFoundException(pollId));
        String strippedName = participantName == null ? "" : participantName.strip();
        Ballot ballot = ballotRepository.findByPollIdAndParticipantName(pollId, strippedName)
                .orElseThrow(() -> new BallotNotFoundException(pollId, strippedName));
        if (!ballot.matchesPin(plainPin)) {
            throw new PinMismatchException(pollId, strippedName);
        }
        ballot.changeDates(poll, firstChoiceDates, secondChoiceDates);
        ballotRepository.save(ballot);
    }
}
