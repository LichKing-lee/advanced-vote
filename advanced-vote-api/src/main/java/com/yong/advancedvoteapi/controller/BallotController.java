package com.yong.advancedvoteapi.controller;

import com.yong.advancedvoteapi.domain.Ballot;
import com.yong.advancedvoteapi.service.BallotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class BallotController {

    private final BallotService ballotService;

    @PostMapping("/polls/{pollId}/ballots")
    @ResponseStatus(HttpStatus.CREATED)
    SubmitBallotResponse submit(@PathVariable String pollId, @RequestBody SubmitBallotRequest request) {
        Ballot ballot = ballotService.submit(pollId, request.participantName(), request.pin(), request.firstChoiceDates(), request.secondChoiceDates());
        return new SubmitBallotResponse(ballot.getId());
    }

    @PutMapping("/polls/{pollId}/ballots")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void edit(@PathVariable String pollId, @RequestBody EditBallotRequest request) {
        ballotService.edit(pollId, request.participantName(), request.pin(), request.firstChoiceDates(), request.secondChoiceDates());
    }
}
