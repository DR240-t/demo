package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.View;
import org.springframework.web.servlet.view.InternalResourceView;

/**
 * Страница ошибки в стиле сайта вместо Whitelabel Error Page.
 * Бин с именем "error" заменяет стандартное представление Spring Boot; модель (status, path, ...) заполняет сам Boot.
 */
@Configuration
public class ErrorViewConfig {

    @Bean(name = "error")
    public View errorView() {
        return new InternalResourceView("/WEB-INF/jsp/error.jsp");
    }
}
