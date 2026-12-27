package com.yong.advancedvoteapi.controller;

import com.yong.advancedvoteapi.domain.Poll;
import com.yong.advancedvoteapi.domain.PollNotFoundException;
import com.yong.advancedvoteapi.repository.PollRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/polls")
@RequiredArgsConstructor
class PollController {

    private final PollRepository pollRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    CreatePollResponse create(@RequestBody CreatePollRequest request) {
        Poll poll = Poll.create(request.title(), request.description(), request.pin(), request.candidateDates());
        return new CreatePollResponse(pollRepository.save(poll).getId());
    }

    @GetMapping("/{id}")
    PollResponse get(@PathVariable String id) {
        Poll poll = pollRepository.findById(id).orElseThrow(() -> new PollNotFoundException(id));
        return PollResponse.from(poll);
    }
}
