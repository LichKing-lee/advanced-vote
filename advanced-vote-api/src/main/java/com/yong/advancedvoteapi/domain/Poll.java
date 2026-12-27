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
    private String title;
    private String description;
    @Getter(AccessLevel.NONE)
    private final Pin pin;
    private List<LocalDate> candidateDates;

    private Poll(String id, String title, String description, Pin pin, List<LocalDate> candidateDates) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.pin = pin;
        this.candidateDates = candidateDates;
    }

    public static Poll create(String title, String description, String plainPin, Set<LocalDate> candidateDates) {
        validate(title, description, candidateDates);
        return new Poll(null, title, blankToNull(description), Pin.fromPlain(plainPin), sort(candidateDates));
    }

    public void edit(String title, String description, Set<LocalDate> candidateDates, List<Ballot> ballots) {
        validate(title, description, candidateDates);
        List<LocalDate> removedChosenDates = this.candidateDates.stream()
                .filter(date -> !candidateDates.contains(date))
                .filter(date -> DateCount.of(date, ballots).available() > 0)
                .toList();
        if (!removedChosenDates.isEmpty()) {
            throw InvalidPollException.chosenDatesRemoved(removedChosenDates);
        }
        this.title = title;
        this.description = blankToNull(description);
        this.candidateDates = sort(candidateDates);
    }

    private static void validate(String title, String description, Set<LocalDate> candidateDates) {
        if (title == null || title.isBlank()) {
            throw InvalidPollException.blankTitle();
        }
        if (lengthOf(title) > MAX_TITLE_LENGTH) {
            throw InvalidPollException.titleTooLong(MAX_TITLE_LENGTH);
        }
        if (description != null && !description.isBlank() && lengthOf(description) > MAX_DESCRIPTION_LENGTH) {
            throw InvalidPollException.descriptionTooLong(MAX_DESCRIPTION_LENGTH);
        }
        if (candidateDates == null || candidateDates.isEmpty()) {
            throw InvalidPollException.noCandidateDates();
        }
        if (candidateDates.stream().anyMatch(Objects::isNull)) {
            throw InvalidPollException.nullCandidateDate();
        }
    }

    private static String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text;
    }

    private static List<LocalDate> sort(Set<LocalDate> dates) {
        return List.copyOf(new TreeSet<>(dates));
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
