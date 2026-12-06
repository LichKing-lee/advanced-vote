package com.yong.advancedvote.domain;

/**
 * 투표 상태 (SPEC 5.6).
 * 저장된 값이 {@code OPEN}이어도 마감 시각이 지났으면 조회할 때 {@code CLOSED}로 취급한다.
 */
public enum PollStatus {
    OPEN,
    CLOSED
}
