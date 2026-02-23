package com.portfolio.configuration.swaggerapi;


import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for customizing OpenAPI (Swagger) documentation.
 * Provides metadata, security scheme (JWT Bearer), and other settings.
 */


@Configuration
public class OpenApiConfig {

    /**
     * Defines the main OpenAPI bean with custom metadata and security configuration.
     * @return customized OpenAPI instance
     */




    @Bean
        public OpenAPI customOpenAPI() {
            final String securitySchemeName = "bearerAuth";

            return new OpenAPI()
                    .info(new Info()
                            .title("Personal Website API")
                            .version("1.0.0")
                            .description("REST API for Personal Website\n" +
                                    "Public: /auth/login, /profile\n" +
                                    "Protected: /paneladmin/** (requires JWT with ROLE_ADMIN)"))

                    .components(new Components()
                            .addSecuritySchemes(securitySchemeName,
                                    new SecurityScheme()
                                            .name(securitySchemeName)
                                            .type(SecurityScheme.Type.HTTP)
                                            .scheme("bearer")
                                            .bearerFormat("JWT")
                                            .description("Enter JWT token: Bearer {token}")));

                    // ← این خط را اضافه کن (حتی اگر خالی باشد، دکمه Authorize ظاهر می‌شود)
                   // .addSecurityItem(new SecurityRequirement().addList(securitySchemeName));  // یا .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))

        }




}
