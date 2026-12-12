package com.yong.advancedvote.persistence;

import com.yong.advancedvote.domain.Poll;
import com.yong.advancedvote.domain.PollId;
import java.util.Optional;
import org.springframework.data.repository.Repository;

/**
 * {@code polls} 저장소. {@code MongoRepository}가 아니라 {@link Repository}를 상속해 필요한 메서드만 공개한다.
 * {@code save()}는 id를 직접 넣는 이 프로젝트에서 항상 "통째로 교체 + upsert"로 동작해 SPEC 6장 동시성 규칙과 부딪힌다.
 * 선언한 메서드는 이름이 같은 기본 구현({@code SimpleMongoRepository})으로 연결된다.
 */
public interface PollRepository extends Repository<Poll, PollId> {

    /** 새 투표를 저장한다. 같은 id가 이미 있으면 {@link org.springframework.dao.DuplicateKeyException}. */
    Poll insert(Poll poll);

    Optional<Poll> findById(PollId id);
}
