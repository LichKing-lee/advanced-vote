package com.yong.advancedvoteapi.controller;

import com.yong.advancedvote.core.exception.ErrorCode;

record ErrorResponse(String code, String message) {

    static ErrorResponse of(ErrorCode errorCode, String message) {
        return new ErrorResponse(errorCode.value(), message);
    }
}
