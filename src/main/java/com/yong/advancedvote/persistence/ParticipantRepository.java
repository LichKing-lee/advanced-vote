package com.yong.advancedvote.persistence;

import com.yong.advancedvote.domain.Participant;
import com.yong.advancedvote.domain.ParticipantId;
import com.yong.advancedvote.domain.PollId;
import java.util.List;
import org.springframework.data.repository.Repository;

public interface ParticipantRepository extends Repository<Participant, ParticipantId> {
    Participant insert(Participant participant);

    List<Participant> findByPollIdOrderByCreatedAtAsc(PollId pollId);
}
