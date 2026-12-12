package com.yong.advancedvote.persistence.converter;

import com.yong.advancedvote.domain.PollOptionId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

@WritingConverter
public class PollOptionIdToLongConverter implements Converter<PollOptionId, Long> {

    @Override
    public Long convert(PollOptionId source) {
        return source.value();
    }
}
