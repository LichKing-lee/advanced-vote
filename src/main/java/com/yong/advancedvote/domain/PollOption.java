package com.yong.advancedvote.domain;

/** 투표의 후보 (SPEC 2장). {@code order}는 등록 순서이며 순위의 마지막 동점 처리에 쓴다. */
public record PollOption(String id, String label, int order) {
}
