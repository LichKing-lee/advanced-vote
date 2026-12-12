package com.yong.advancedvote.domain;

import org.springframework.data.mongodb.core.mapping.Field;

/**
 * 투표의 후보 (SPEC 2장). {@code order}는 등록 순서이며 순위의 마지막 동점 처리에 쓴다.
 * {@link Poll}에 임베딩된다. {@code id}는 {@code @Field("id")}로 이름을 고정한다. 그렇지 않으면 Spring Data가 {@code id} 속성을 {@code _id}로 저장한다.
 */
public record PollOption(@Field("id") String id, String label, int order) {
}
