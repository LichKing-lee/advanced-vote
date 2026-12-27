package com.yong.advancedvoteapi.controller;

import com.yong.advancedvoteapi.domain.DateRank;

import java.time.LocalDate;

record DateRankResponse(int rank, LocalDate date, int availableCount, int firstChoiceCount, int secondChoiceCount) {

    static DateRankResponse from(DateRank dateRank) {
        return new DateRankResponse(dateRank.rank(), dateRank.date(), dateRank.availableCount(), dateRank.firstChoiceCount(), dateRank.secondChoiceCount());
    }
}
