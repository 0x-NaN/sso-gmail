package com.oxnan.backend.cfg;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerCfg
{
    @Bean
    public OpenAPI ApiDoc()
    {
        String Scheme="BearerAuth";

        return new OpenAPI()
                .info(new Info().title("sso-gmail API").version("1.0"))
                .addSecurityItem(new SecurityRequirement().addList(Scheme))
                .components(new Components()
                        .addSecuritySchemes(Scheme, new SecurityScheme()
                                .name(Scheme)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}