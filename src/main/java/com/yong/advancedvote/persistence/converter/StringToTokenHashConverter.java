package com.yong.advancedvote.persistence.converter;

import com.yong.advancedvote.domain.TokenHash;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
public class StringToTokenHashConverter implements Converter<String, TokenHash> {

    @Override
    public TokenHash convert(String source) {
        return new TokenHash(source);
    }
}
