package com.example.demo.util;

import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.LinkedHashMap;
import java.util.Map;

/** Превращает ошибки валидации в Map "поле -> сообщение" для вывода рядом с полями в JSP. */
public final class FormErrors {

    private FormErrors() {
    }

    public static Map<String, String> from(BindingResult result) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fe : result.getFieldErrors()) {
            String message = fe.isBindingFailure() ? "Некорректное значение поля" : fe.getDefaultMessage();
            errors.putIfAbsent(fe.getField(), message);
        }
        result.getGlobalErrors().forEach(ge -> errors.putIfAbsent("global", ge.getDefaultMessage()));
        return errors;
    }
}
