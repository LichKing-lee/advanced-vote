package com.yong.advancedvote.domain;

import java.util.List;
import java.util.Optional;

/**
 * 투표 결과 (SPEC 4장). {@code ranking}은 1위부터 정렬되어 있고, 응답한 참여자가 없으면 비어 있다.
 * 결과 설명 문장은 프론트엔드가 이 데이터로 만든다.
 */
public record PollResult(Status status, int participantCount, List<OptionTally> ranking) {

    public enum Status {
        /** 1위 후보에 불가가 없다. */
        ALL_AVAILABLE,
        /** 1위 후보에도 불가가 있다. */
        NO_OPTION_FOR_ALL,
        /** 응답한 참여자가 없다. */
        NO_RESPONSES
    }

    public PollResult {
        ranking = List.copyOf(ranking);
    }

    public Optional<OptionTally> winner() {
        return ranking.stream().findFirst();
    }
}
