package com.yong.advancedvote.persistence;

import com.yong.advancedvote.domain.ParticipantId;
import com.yong.advancedvote.domain.PollId;
import java.util.List;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;

/**
 * id 값 객체를 문자열로 저장하고 읽는 컨버터 (SPEC 6장 모양 유지).
 * 컨버터가 없으면 Spring Data가 값 객체를 임베디드 다큐먼트({@code "_id": {"value": "..."}})로 저장한다.
 * 저장할 때뿐 아니라 쿼리 파라미터를 변환할 때도 쓰인다.
 */
final class IdConverters {

    private IdConverters() {
    }

    static List<Converter<?, ?>> all() {
        return List.of(
                PollIdToString.INSTANCE, StringToPollId.INSTANCE,
                ParticipantIdToString.INSTANCE, StringToParticipantId.INSTANCE);
    }

    @WritingConverter
    enum PollIdToString implements Converter<PollId, String> {
        INSTANCE;

        @Override
        public String convert(PollId source) {
            return source.value();
        }
    }

    @ReadingConverter
    enum StringToPollId implements Converter<String, PollId> {
        INSTANCE;

        @Override
        public PollId convert(String source) {
            return new PollId(source);
        }
    }

    @WritingConverter
    enum ParticipantIdToString implements Converter<ParticipantId, String> {
        INSTANCE;

        @Override
        public String convert(ParticipantId source) {
            return source.value();
        }
    }

    @ReadingConverter
    enum StringToParticipantId implements Converter<String, ParticipantId> {
        INSTANCE;

        @Override
        public ParticipantId convert(String source) {
            return new ParticipantId(source);
        }
    }
}
