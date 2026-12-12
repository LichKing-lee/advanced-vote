package com.yong.advancedvote.persistence;

import com.yong.advancedvote.domain.Participant;
import com.yong.advancedvote.domain.ParticipantId;
import com.yong.advancedvote.domain.PollId;
import java.util.List;
import org.springframework.data.repository.Repository;

/**
 * {@code participants} 저장소. {@link PollRepository}와 같은 이유로 {@code save()}를 공개하지 않는다.
 */
public interface ParticipantRepository extends Repository<Participant, ParticipantId> {

    /** 새 참여자를 저장한다. 같은 id가 이미 있으면 {@link org.springframework.dao.DuplicateKeyException}. */
    Participant insert(Participant participant);

    /** 투표의 참여자 목록을 참여 순서대로 돌려준다. 참여자는 투표당 최대 100명이라 정렬은 메모리에서 해도 된다. */
    List<Participant> findByPollIdOrderByCreatedAtAsc(PollId pollId);
}
