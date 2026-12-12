package com.yong.advancedvote.persistence.converter;

import com.yong.advancedvote.domain.PinHash;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
public class StringToPinHashConverter implements Converter<String, PinHash> {

    @Override
    public PinHash convert(String source) {
        return new PinHash(source);
    }
}
