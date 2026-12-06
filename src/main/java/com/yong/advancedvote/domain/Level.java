package com.yong.advancedvote.domain;

/**
 * 참여자가 후보에 고를 수 있는 선호 단계 (SPEC 3장).
 * 불가는 단계가 아니라 "단계를 고르지 않은 상태"이므로 여기에 없다.
 */
public enum Level {
    /** 좋아요 */
    GREAT,
    /** 조정하면 가능 */
    IF_NEEDED
}
