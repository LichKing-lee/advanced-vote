package com.yong.advancedvoteapi.domain;

import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@Getter
@Document("polls")
public class Poll {

    @Id
    private String id;
    private final String title;
    private final String description;
    private final List<LocalDate> candidateDates;

    private Poll(String id, String title, String description, List<LocalDate> candidateDates) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.candidateDates = candidateDates;
    }

    public static Poll create(String title, String description, Set<LocalDate> candidateDates) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("투표 제목은 비어 있을 수 없습니다.");
        }
        if (candidateDates == null || candidateDates.isEmpty()) {
            throw new IllegalArgumentException("후보 날짜는 하나 이상이어야 합니다.");
        }
        String normalizedDescription = description == null || description.isBlank() ? null : description;
        return new Poll(null, title, normalizedDescription, List.copyOf(new TreeSet<>(candidateDates)));
    }
}
