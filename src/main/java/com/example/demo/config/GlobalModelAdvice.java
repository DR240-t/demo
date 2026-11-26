package com.example.demo.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.LocalDate;

@ControllerAdvice
public class GlobalModelAdvice {

    /** Сегодняшняя дата доступна во всех JSP как ${today} (для min у полей date и проверки закрытой записи). */
    @ModelAttribute("today")
    public LocalDate today() {
        return LocalDate.now();
    }
}
