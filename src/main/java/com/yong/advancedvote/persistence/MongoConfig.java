package com.yong.advancedvote.persistence;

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

    /**
     * id 값 객체 컨버터를 등록한다 ({@link IdConverters}).
     * 이 빈이 Spring Boot의 기본 {@code MongoCustomConversions}를 대신하므로,
     * {@code spring.data.mongodb.representation.big-decimal} 설정은 적용되지 않는다 (지금은 쓰지 않는다).
     */
    @Bean
    MongoCustomConversions mongoCustomConversions() {
        return MongoCustomConversions.create(adapter -> adapter.registerConverters(IdConverters.all()));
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
