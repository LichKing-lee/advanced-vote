package com.yong.advancedvoteapi.service;

import com.yong.advancedvoteapi.domain.Ballot;
import com.yong.advancedvoteapi.domain.PinMismatchException;
import com.yong.advancedvoteapi.domain.Poll;
import com.yong.advancedvoteapi.repository.BallotRepository;
import com.yong.advancedvoteapi.repository.PollRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PollService {

    private final PollRepository pollRepository;
    private final BallotRepository ballotRepository;

    public void edit(String pollId, String plainPin, String title, String description, Set<LocalDate> candidateDates) {
        Poll poll = getPollWithPin(pollId, plainPin);
        List<Ballot> ballots = ballotRepository.findAllByPollIdOrderByParticipantName(pollId);
        poll.edit(title, description, candidateDates, ballots);
        pollRepository.save(poll);
    }

    public void delete(String pollId, String plainPin) {
        Poll poll = getPollWithPin(pollId, plainPin);
        pollRepository.delete(poll);
        ballotRepository.deleteAllByPollId(pollId);
    }

    private Poll getPollWithPin(String pollId, String plainPin) {
        Poll poll = pollRepository.getById(pollId);
        if (!poll.matchesPin(plainPin)) {
            throw PinMismatchException.poll(pollId);
        }
        return poll;
    }
}
