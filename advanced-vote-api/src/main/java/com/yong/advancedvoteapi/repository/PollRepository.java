package com.yong.advancedvoteapi.repository;

import com.yong.advancedvoteapi.domain.Poll;
import com.yong.advancedvoteapi.domain.PollNotFoundException;
import org.springframework.data.repository.Repository;

import java.util.Optional;

public interface PollRepository extends Repository<Poll, String> {

    Poll save(Poll poll);

    Optional<Poll> findById(String id);

    void delete(Poll poll);

    default Poll getById(String id) {
        return findById(id).orElseThrow(() -> new PollNotFoundException(id));
    }
}
