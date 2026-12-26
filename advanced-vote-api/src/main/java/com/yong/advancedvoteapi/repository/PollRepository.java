package com.yong.advancedvoteapi.repository;

import com.yong.advancedvoteapi.domain.Poll;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PollRepository extends MongoRepository<Poll, String> {
}
