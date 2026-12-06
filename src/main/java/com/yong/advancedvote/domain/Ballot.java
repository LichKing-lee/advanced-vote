package com.yong.advancedvote.domain;

import java.util.Map;
import java.util.Optional;

/**
 * 한 참여자가 채운 투표지. {@code responses}의 키는 후보 id다.
 * 응답이 없는 후보는 불가다 (SPEC 3장).
 */
public record Ballot(String participantName, Map<String, Response> responses) {

    public Ballot {
        responses = Map.copyOf(responses);
    }

    public Optional<Response> responseFor(String optionId) {
        return Optional.ofNullable(responses.get(optionId));
    }
}
