package com.yong.advancedvote.domain;

import java.util.List;
import java.util.Optional;

public record PollResult(Status status, int participantCount, List<OptionTally> ranking) {

    public enum Status {
        ALL_AVAILABLE,
        NO_OPTION_FOR_ALL,
        NO_RESPONSES
    }

    public PollResult {
        ranking = List.copyOf(ranking);
    }

    public Optional<OptionTally> winner() {
        return ranking.stream().findFirst();
    }
}
