package com.yong.advancedvote.application;

import com.yong.advancedvote.domain.Poll;
import com.yong.advancedvote.domain.PollId;
import com.yong.advancedvote.domain.Token;
import com.yong.advancedvote.persistence.PollRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

@Service
public class PollService {

    private final PollRepository pollRepository;
    private final Clock clock;

    public PollService(PollRepository pollRepository, Clock clock) {
        this.pollRepository = pollRepository;
        this.clock = clock;
    }

    public PollCreation create(
            String title, @Nullable String description, List<String> optionLabels, @Nullable Instant deadline) {
        PollId id = PollId.generate();
        Token adminToken = Token.generate();
        Poll poll = Poll.create(
                id, adminToken.hash(), title, description, optionLabels, deadline, clock.instant());
        pollRepository.insert(poll);
        return new PollCreation(id, adminToken);
    }
}
