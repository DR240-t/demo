package com.example.demo.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // JSP отдаются через forward/error-dispatch: их проверять не нужно,
                // иначе возможен бесконечный редирект на /login (ERR_TOO_MANY_REDIRECTS)
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                // публично: главная, вход, регистрация, страница 403 и служебные
                .requestMatchers("/", "/login", "/register", "/403", "/error").permitAll()
                // публично только ЧТЕНИЕ каталога курсов
                .requestMatchers(HttpMethod.GET, "/courses", "/api/courses", "/api/courses/**").permitAll()
                // админ: управление курсами, студентами, преподавателями и весь REST API
                .requestMatchers("/courses/**", "/students/**", "/teachers/**", "/enrollments/**", "/api/**").hasRole("ADMIN")
                // преподаватель: свои курсы и оценки
                .requestMatchers("/teacher/**").hasRole("TEACHER")
                // пользователь: запись на курсы и личный кабинет
                .requestMatchers("/enroll/**", "/my/**").hasRole("USER")
                .anyRequest().authenticated()
            )
            // CSRF включён для всех веб-форм; REST API (/api/**) вызывается из Postman без токена
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .exceptionHandling(ex -> ex.accessDeniedPage("/403"));

        return http.build();
    }
}
