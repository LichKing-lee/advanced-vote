package com.yong.advancedvoteapi.repository;

import com.yong.advancedvoteapi.domain.Ballot;
import org.springframework.data.repository.Repository;

public interface BallotRepository extends Repository<Ballot, String> {

    Ballot save(Ballot ballot);
}
