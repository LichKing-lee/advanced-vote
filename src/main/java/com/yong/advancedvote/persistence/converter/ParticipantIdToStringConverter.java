package com.yong.advancedvote.persistence.converter;

import com.yong.advancedvote.domain.ParticipantId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

@WritingConverter
public class ParticipantIdToStringConverter implements Converter<ParticipantId, String> {

    @Override
    public String convert(ParticipantId source) {
        return source.value();
    }
}
