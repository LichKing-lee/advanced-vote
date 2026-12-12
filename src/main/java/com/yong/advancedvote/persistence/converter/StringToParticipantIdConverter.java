package com.yong.advancedvote.persistence.converter;

import com.yong.advancedvote.domain.ParticipantId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
public class StringToParticipantIdConverter implements Converter<String, ParticipantId> {

    @Override
    public ParticipantId convert(String source) {
        return new ParticipantId(source);
    }
}
