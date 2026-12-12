package com.yong.advancedvote.persistence.converter;

import com.yong.advancedvote.domain.PinHash;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

@WritingConverter
public class PinHashToStringConverter implements Converter<PinHash, String> {

    @Override
    public String convert(PinHash source) {
        return source.value();
    }
}
