package com.yong.advancedvote.domain;

import org.springframework.data.mongodb.core.mapping.Field;

/**
 *  {@code @Field("id")}가 없으면 Spring Data가 {@code id}를 {@code _id}로 저장한다.
 */
public record PollOption(@Field("id") PollOptionId id, String label, int order) {
}
