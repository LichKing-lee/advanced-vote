package com.yong.advancedvoteapi.controller;

import com.yong.advancedvoteapi.domain.Poll;
import com.yong.advancedvoteapi.repository.PollRepository;
import com.yong.advancedvoteapi.service.PollService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class PollController {

    private final PollRepository pollRepository;
    private final PollService pollService;

    @Operation(summary = "투표 생성")
    @PostMapping("/polls")
    @ResponseStatus(HttpStatus.CREATED)
    CreatePollResponse create(@RequestBody CreatePollRequest request) {
        Poll poll = Poll.create(request.title(), request.description(), request.pin(), request.candidateDates());
        return new CreatePollResponse(pollRepository.save(poll).getId());
    }

    @Operation(summary = "투표 조회")
    @GetMapping("/polls/{id}")
    PollResponse get(@PathVariable String id) {
        Poll poll = pollRepository.getById(id);
        return PollResponse.from(poll);
    }

    @Operation(summary = "투표 수정")
    @PutMapping("/polls/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void edit(@PathVariable String id, @RequestBody EditPollRequest request) {
        pollService.edit(id, request.pin(), request.title(), request.description(), request.candidateDates());
    }

    @Operation(summary = "투표 삭제")
    @DeleteMapping("/polls/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable String id, @RequestBody DeletePollRequest request) {
        pollService.delete(id, request.pin());
    }
}
