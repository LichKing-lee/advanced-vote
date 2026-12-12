package com.yong.advancedvote.persistence;

import com.yong.advancedvote.domain.Poll;
import com.yong.advancedvote.domain.PollId;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface PollRepository extends Repository<Poll, PollId> {
    Poll insert(Poll poll);

    Optional<Poll> findById(PollId id);
}
