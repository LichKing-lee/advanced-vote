package com.yong.advancedvoteapi.controller;

import java.time.LocalDate;
import java.util.Set;

record EditPollRequest(String pin, String title, String description, Set<LocalDate> candidateDates) {
}
