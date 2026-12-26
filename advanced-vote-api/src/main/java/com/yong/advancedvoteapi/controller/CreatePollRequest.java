package com.yong.advancedvoteapi.controller;

import java.time.LocalDate;
import java.util.Set;

record CreatePollRequest(String title, String description, String pin, Set<LocalDate> candidateDates) {
}
