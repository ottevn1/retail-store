package ru.university.retailstore.config;

import java.util.List;
import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.*;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.*;

@Configuration
public class OpenApiConfig {
    @Bean org.springdoc.core.customizers.OpenApiCustomizer russianDescriptions() {
        return api -> {
            api.setTags(tags());
            Paths ordered = new Paths();
            for (String path : List.of(
                    "/api/auth/change_password", "/api/auth/refresh", "/api/auth/logout", "/api/auth/login", "/api/auth/info",
                    "/api/users/{id}", "/api/users", "/api/suppliers/{id}", "/api/suppliers",
                    "/api/stores/{id}", "/api/stores",
                    "/api/products", "/api/products/{id}/photo", "/api/products/import", "/api/products/{id}",
                    "/api/categories/{id}", "/api/categories", "/api/sales",
                    "/api/analytics/top-products", "/api/analytics/abc", "/api/reports/revenue/export")) {
                if (api.getPaths().containsKey(path)) ordered.addPathItem(path, api.getPaths().get(path));
            }
            api.getPaths().forEach((path, item) -> {
                if (!ordered.containsKey(path)) ordered.addPathItem(path, item);
            });
            api.setPaths(ordered);
            api.getPaths().forEach((path, item) -> item.readOperations().forEach(operation -> {
            if (operation.getParameters() != null) operation.getParameters().forEach(parameter -> {
                switch (parameter.getName()) {
                    case "page" -> parameter.setDescription("Номер страницы с нуля");
                    case "size" -> parameter.setDescription("Количество записей на странице");
                    case "sort" -> parameter.setDescription("Сортировка: имя поля и направление, например soldAt,desc");
                    default -> { }
                }
            });
            if (operation.getResponses() != null) operation.getResponses().forEach((code, response) -> {
                String text = switch (code) {
                    case "200" -> "Запрос выполнен успешно";
                    case "201" -> "Запись создана";
                    case "204" -> "Операция выполнена, тело ответа отсутствует";
                    case "400" -> "Неверные данные или параметры запроса";
                    case "401" -> "Требуется вход или действующий токен";
                    case "403" -> "Недостаточно прав";
                    case "404" -> "Запись не найдена";
                    case "409" -> "Недостаточный остаток или конфликт связанных данных";
                    case "413" -> "Превышен допустимый размер файла";
                    default -> response.getDescription();
                };
                response.setDescription(text);
            });
            }));
        };
    }
    private List<Tag> tags() {
        return List.of(new Tag().name("Authentication").description("API для аутентификации и управления сессиями"),
                new Tag().name("Кассиры и пользователи"), new Tag().name("Поставщики"),
                new Tag().name("Магазины"), new Tag().name("Каталог товаров"), new Tag().name("Категории"),
                new Tag().name("Продажи"), new Tag().name("Аналитика"), new Tag().name("Отчёты"));
    }

    @Bean OpenAPI openAPI() {
        return new OpenAPI().info(new Info().title("Учёт продаж и склад розничного магазина").version("1.0")
                .description("Для работы в Swagger выполните POST /api/auth/login. Браузер автоматически запоминает сессию. "
                        + "ADMIN — все операции; MANAGER — справочники и товары; CASHIER — просмотр и продажи от своего имени."))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")
                                .description("Для внешних клиентов: accessToken из ответа /api/auth/login"))
                        .addSecuritySchemes("cookieAuth", new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE).name("access_token")
                                .description("Заполняется автоматически после входа в браузере")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .addSecurityItem(new SecurityRequirement().addList("cookieAuth"))
                .tags(tags());
    }
}
