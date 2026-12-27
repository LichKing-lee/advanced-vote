package com.yong.advancedvoteapi.repository;

import com.yong.advancedvoteapi.domain.Ballot;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface BallotRepository extends Repository<Ballot, String> {

    Ballot save(Ballot ballot);

    Optional<Ballot> findByPollIdAndParticipantName(String pollId, String participantName);

    List<Ballot> findAllByPollIdOrderByParticipantName(String pollId);

    void deleteAllByPollId(String pollId);
}
