package com.yong.advancedvoteapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(new Info().title("투표 진행 시스템 API").version("v1"));
    }

    @Bean
    public OpenApiCustomizer errorResponseCustomizer() {
        ApiResponse clientError = errorResponse("잘못된 요청. message에 사용자에게 보여줄 안내 메시지가 있다.");
        ApiResponse serverError = errorResponse("서버 오류. message에 사용자에게 보여줄 안내 메시지가 있다.");
        return openApi -> openApi.getPaths().values().stream()
                .flatMap(path -> path.readOperations().stream())
                .forEach(operation -> operation.getResponses()
                        .addApiResponse("400", clientError)
                        .addApiResponse("500", serverError));
    }

    private ApiResponse errorResponse(String description) {
        Schema<?> schema = new Schema<>().$ref("#/components/schemas/ErrorResponse");
        return new ApiResponse()
                .description(description)
                .content(new Content().addMediaType("application/json", new MediaType().schema(schema)));
    }
}
