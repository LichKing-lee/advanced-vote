package com.yong.advancedvote.persistence.converter;

import com.yong.advancedvote.domain.PollId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

@WritingConverter
public class PollIdToStringConverter implements Converter<PollId, String> {

    @Override
    public String convert(PollId source) {
        return source.value();
    }
}
