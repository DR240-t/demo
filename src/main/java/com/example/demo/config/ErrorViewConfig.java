package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.View;
import org.springframework.web.servlet.view.InternalResourceView;

@Configuration
public class ErrorViewConfig {

    @Bean(name = "error")
    public View errorView() {
        return new InternalResourceView("/WEB-INF/jsp/error.jsp");
    }
}
