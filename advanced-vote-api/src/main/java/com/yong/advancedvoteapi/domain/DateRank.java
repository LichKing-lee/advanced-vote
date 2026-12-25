package com.yong.advancedvoteapi.domain;

import java.time.LocalDate;

public record DateRank(int rank, LocalDate date, int firstChoiceCount, int secondChoiceCount) {

    public int availableCount() {
        return firstChoiceCount + secondChoiceCount;
    }
}
