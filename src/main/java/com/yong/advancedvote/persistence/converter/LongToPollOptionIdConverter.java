package com.yong.advancedvote.persistence.converter;

import com.yong.advancedvote.domain.PollOptionId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
public class LongToPollOptionIdConverter implements Converter<Long, PollOptionId> {

    @Override
    public PollOptionId convert(Long source) {
        return new PollOptionId(source);
    }
}
