package com.yong.advancedvote.persistence;

import com.yong.advancedvote.domain.Participant;
import com.yong.advancedvote.domain.Poll;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.stereotype.Component;

/**
 * 같은 정의의 인덱스가 이미 있으면 MongoDB가 아무것도 하지 않으므로 재시작해도 안전하다.
 * 이름·키·옵션 중 하나라도 다른 인덱스가 이미 있으면 오류가 나서 앱이 시작되지 않는다.
 * 정의를 바꿀 때는 기존 인덱스를 먼저 지운다({@code dropIndex}).
 */
@Component
public class MongoSchema implements SmartInitializingSingleton {

    /** MongoDB가 붙이는 기본 이름과 같게 둔다. 같은 키에 다른 이름으로 만들면 이미 있는 인덱스와 충돌한다. */
    static final String PARTICIPANT_POLL_ID_NAME = "pollId_1_name_1";

    private final MongoTemplate mongoTemplate;

    public MongoSchema(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void afterSingletonsInstantiated() {
        createCollectionIfMissing(Poll.class);
        createCollectionIfMissing(Participant.class);

        // 투표 안 이름 중복을 DB가 막는다 (위반 시 DuplicateKeyException → DUPLICATE_NAME). 투표별 참여자 조회에도 쓴다.
        mongoTemplate.indexOps(Participant.class)
                .createIndex(new Index()
                .on("pollId", Direction.ASC)
                .on("name", Direction.ASC)
                .unique()
                .named(PARTICIPANT_POLL_ID_NAME));
    }

    private void createCollectionIfMissing(Class<?> entityClass) {
        if (mongoTemplate.collectionExists(entityClass)) {
            return;
        }
        try {
            mongoTemplate.createCollection(entityClass);
        } catch (DataAccessException e) {
            if (!mongoTemplate.collectionExists(entityClass)) {
                throw e;
            }
        }
    }
}
