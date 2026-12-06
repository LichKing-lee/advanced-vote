package com.yong.advancedvote.domain;

/** 한 후보에 불가를 준 참여자와 불가 사유 메모(없으면 null). */
public record Veto(String participantName, String memo) {
}
