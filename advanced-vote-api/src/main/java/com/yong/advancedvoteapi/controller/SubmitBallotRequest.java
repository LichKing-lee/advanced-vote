package com.yong.advancedvoteapi.controller;

import java.time.LocalDate;
import java.util.Set;

record SubmitBallotRequest(String participantName, String pin, Set<LocalDate> firstChoiceDates, Set<LocalDate> secondChoiceDates) {
}
