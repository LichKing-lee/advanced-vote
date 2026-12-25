package com.yong.advancedvote.core.exception;

public record ErrorCode(String value) {
    public static final ErrorCode DEFAULT = new ErrorCode("ERROR");
}
