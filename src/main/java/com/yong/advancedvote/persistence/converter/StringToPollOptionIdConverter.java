package com.yong.advancedvote.persistence.converter;

import com.yong.advancedvote.domain.PollOptionId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
public class StringToPollOptionIdConverter implements Converter<String, PollOptionId> {

    @Override
    public PollOptionId convert(String source) {
        return new PollOptionId(source);
    }
}
