package com.example.ordermanagement.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Order Management Platform API",
        version = "1.0.0",
        description = """
            API для системи управління замовленнями та товарами.
            
            ### Основні можливості:
            - Управління товарами (CRUD)
            - Управління замовленнями
            - Керування користувачами
            - JWT авторизація з ролями ADMIN та CLIENT
            
            ### Авторизація:
            Використовуйте JWT токен у заголовку: `Authorization: Bearer <token>`
            """,
        contact = @Contact(
            name = "Order Management Team",
            email = "support@ordermanagement.com",
            url = "https://github.com/ordermanagement"
        ),
        license = @License(
            name = "MIT License",
            url = "https://opensource.org/licenses/MIT"
        )
    ),
    servers = {
        @Server(
            url = "http://localhost:8081",
            description = "Локальна розробка"
        ),
        @Server(
            url = "http://localhost:8080",
            description = "Альтернативний порт"
        )
    }
)
@SecurityScheme(
    name = "Bearer Authentication",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    scheme = "bearer",
    description = "JWT токен для авторизації. Формат: Bearer <token>"
)
public class OpenApiConfig {
}


