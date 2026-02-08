package edu.fra.uas.tenant_service.config;

import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenApiCustomizer tenantHeaderCustomizer() {
        return openApi -> openApi.getPaths().values().forEach(pathItem ->
                pathItem.readOperations().forEach(op -> {
                    boolean hasTenantKey = op.getParameters() != null && op.getParameters().stream()
                            .anyMatch(p -> "tenantKey".equals(p.getName()));

                    if (hasTenantKey) {
                        op.addParametersItem(new Parameter()
                                .in("header")
                                .name("X-Tenant-Id")
                                .required(true)
                                .description("Must match tenantKey path parameter")
                                .schema(new StringSchema()));
                    }
                })
        );
    }
}

