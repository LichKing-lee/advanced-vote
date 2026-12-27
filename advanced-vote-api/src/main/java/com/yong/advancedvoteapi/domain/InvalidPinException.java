package com.yong.advancedvoteapi.domain;

import com.yong.advancedvote.core.exception.AdvancedVoteClientException;
import com.yong.advancedvote.core.exception.ErrorCode;
import com.yong.advancedvote.core.exception.LogLevel;

public class InvalidPinException extends AdvancedVoteClientException {

    public InvalidPinException(String plainPin) {
        super(ErrorCode.DEFAULT, "PIN은 숫자 4자리여야 합니다.", LogLevel.WARN, "PIN은 숫자 4자리여야 합니다. (입력값: [%s])".formatted(plainPin));
    }
}
