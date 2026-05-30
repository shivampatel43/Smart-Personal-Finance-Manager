package com.shivam.finance.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.*;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Smart Finance Manager API",
        version = "1.0",
        description = """
            Personal Finance Manager — Spring Boot 3 + JWT

            Portfolio:
            https://shivampatel43.github.io/shivam-portfolio/

            LinkedIn:
            https://www.linkedin.com/in/shivamkumary/

            GitHub:
            https://github.com/shivampatel43

            Contact:
            rajshivampatel62@gmail.com
            Phone: +91 8102728398
            """,
        contact = @Contact(
            name = "Shivam Kumar",
            email = "rajshivampatel62@gmail.com",
            url = "https://shivampatel43.github.io/shivam-portfolio/"
        )
    )
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    scheme = "bearer"
)
public class SwaggerConfig {}