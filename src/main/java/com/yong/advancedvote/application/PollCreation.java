package com.yong.advancedvote.application;

import com.yong.advancedvote.domain.PollId;
import com.yong.advancedvote.domain.Token;

public record PollCreation(PollId pollId, Token adminToken) {
}
