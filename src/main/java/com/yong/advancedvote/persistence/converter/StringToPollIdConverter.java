package com.yong.advancedvote.persistence.converter;

import com.yong.advancedvote.domain.PollId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
public class StringToPollIdConverter implements Converter<String, PollId> {

    @Override
    public PollId convert(String source) {
        return new PollId(source);
    }
}
