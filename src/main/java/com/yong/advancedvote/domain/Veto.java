package com.yong.advancedvote.domain;

import org.jspecify.annotations.Nullable;

public record Veto(String participantName, @Nullable String memo) {
}
