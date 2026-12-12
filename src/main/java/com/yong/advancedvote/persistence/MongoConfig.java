package com.yong.advancedvote.persistence;

import com.yong.advancedvote.persistence.converter.ParticipantIdToStringConverter;
import com.yong.advancedvote.persistence.converter.PinHashToStringConverter;
import com.yong.advancedvote.persistence.converter.PollIdToStringConverter;
import com.yong.advancedvote.persistence.converter.PollOptionIdToStringConverter;
import com.yong.advancedvote.persistence.converter.StringToParticipantIdConverter;
import com.yong.advancedvote.persistence.converter.StringToPinHashConverter;
import com.yong.advancedvote.persistence.converter.StringToPollIdConverter;
import com.yong.advancedvote.persistence.converter.StringToPollOptionIdConverter;
import com.yong.advancedvote.persistence.converter.StringToTokenHashConverter;
import com.yong.advancedvote.persistence.converter.TokenHashToStringConverter;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.DefaultMongoTypeMapper;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

@Configuration(proxyBeanMethods = false)
public class MongoConfig {
    /** 컨버터가 없으면 id 값 객체가 {@code "_id": {"value": "..."}}처럼 임베디드 다큐먼트로 저장된다. */
    @Bean
    MongoCustomConversions mongoCustomConversions() {
        return MongoCustomConversions.create(adapter -> adapter.registerConverters(List.of(
                new PollIdToStringConverter(),
                new StringToPollIdConverter(),
                new ParticipantIdToStringConverter(),
                new StringToParticipantIdConverter(),
                new PollOptionIdToStringConverter(),
                new StringToPollOptionIdConverter(),
                new PinHashToStringConverter(),
                new StringToPinHashConverter(),
                new TokenHashToStringConverter(),
                new StringToTokenHashConverter())));
    }

    /**
     * Spring Boot의 기본 컨버터(DataMongoConfiguration)와 같게 만들고, 타입 힌트({@code _class})만 끈다.
     * 컬렉션 하나에 다큐먼트 타입 하나만 저장하므로 다형성을 위한 힌트가 필요 없고,
     * 저장 모양을 SPEC 6장과 같게 유지한다. 읽을 때는 코드가 넘긴 타입으로 만든다.
     * 다형성이 필요해지면 {@code _class}를 다시 켜기보다 구분 필드를 도메인에 명시한다.
     */
    @Bean
    MappingMongoConverter mappingMongoConverter(
            MongoDatabaseFactory factory, MongoMappingContext context, MongoCustomConversions conversions) {
        MappingMongoConverter converter = new MappingMongoConverter(new DefaultDbRefResolver(factory), context);
        converter.setCustomConversions(conversions);
        converter.setTypeMapper(new DefaultMongoTypeMapper(null));
        return converter;
    }
}
