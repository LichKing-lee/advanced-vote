package com.yong.advancedvoteapi.domain;

import lombok.AccessLevel;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

@Getter
@Document("polls")
public class Poll {

    private static final int MAX_TITLE_LENGTH = 50;
    private static final int MAX_DESCRIPTION_LENGTH = 500;
    private static final Comparator<DateCount> BEST_FIRST = Comparator.comparingInt(DateCount::available)
            .thenComparingInt(DateCount::first)
            .reversed();

    @Id
    private String id;
    private final String title;
    private final String description;
    @Getter(AccessLevel.NONE)
    private final Pin pin;
    private final List<LocalDate> candidateDates;

    private Poll(String id, String title, String description, Pin pin, List<LocalDate> candidateDates) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.pin = pin;
        this.candidateDates = candidateDates;
    }

    public static Poll create(String title, String description, String plainPin, Set<LocalDate> candidateDates) {
        if (title == null || title.isBlank()) {
            throw new InvalidPollException("투표 제목은 비어 있을 수 없습니다.");
        }
        if (lengthOf(title) > MAX_TITLE_LENGTH) {
            throw new InvalidPollException("투표 제목은 " + MAX_TITLE_LENGTH + "자를 넘을 수 없습니다.");
        }
        String normalizedDescription = description == null || description.isBlank() ? null : description;
        if (normalizedDescription != null && lengthOf(normalizedDescription) > MAX_DESCRIPTION_LENGTH) {
            throw new InvalidPollException("투표 설명은 " + MAX_DESCRIPTION_LENGTH + "자를 넘을 수 없습니다.");
        }
        if (candidateDates == null || candidateDates.isEmpty()) {
            throw new InvalidPollException("후보 날짜는 하나 이상이어야 합니다.");
        }
        if (candidateDates.stream().anyMatch(Objects::isNull)) {
            throw new InvalidPollException("후보 날짜에 빈 값이 있을 수 없습니다.");
        }
        return new Poll(null, title, normalizedDescription, Pin.fromPlain(plainPin), List.copyOf(new TreeSet<>(candidateDates)));
    }

    private static int lengthOf(String text) {
        return text.codePointCount(0, text.length());
    }

    public boolean matchesPin(String plainPin) {
        return pin.matches(plainPin);
    }

    public List<DateRank> rankDates(List<Ballot> ballots) {
        List<DateCount> counts = candidateDates.stream()
                .map(date -> DateCount.of(date, ballots))
                .sorted(BEST_FIRST.thenComparing(DateCount::date))
                .toList();

        List<DateRank> ranks = new ArrayList<>();
        int rank = 1;
        for (int i = 0; i < counts.size(); i++) {
            DateCount count = counts.get(i);
            if (i > 0 && BEST_FIRST.compare(counts.get(i - 1), count) != 0) {
                rank = i + 1;
            }
            ranks.add(new DateRank(rank, count.date(), count.first(), count.second()));
        }
        return List.copyOf(ranks);
    }

    private record DateCount(LocalDate date, int first, int second) {

        static DateCount of(LocalDate date, List<Ballot> ballots) {
            int first = (int) ballots.stream().filter(ballot -> ballot.getFirstChoiceDates().contains(date)).count();
            int second = (int) ballots.stream().filter(ballot -> ballot.getSecondChoiceDates().contains(date)).count();
            return new DateCount(date, first, second);
        }

        int available() {
            return first + second;
        }
    }
}
