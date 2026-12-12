package com.yong.advancedvote.persistence.converter;

import com.yong.advancedvote.domain.TokenHash;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

@WritingConverter
public class TokenHashToStringConverter implements Converter<TokenHash, String> {

    @Override
    public String convert(TokenHash source) {
        return source.value();
    }
}
