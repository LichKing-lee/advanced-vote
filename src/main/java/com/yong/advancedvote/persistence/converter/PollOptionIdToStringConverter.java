package com.yong.advancedvote.persistence.converter;

import com.yong.advancedvote.domain.PollOptionId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

@WritingConverter
public class PollOptionIdToStringConverter implements Converter<PollOptionId, String> {

    @Override
    public String convert(PollOptionId source) {
        return source.value();
    }
}
