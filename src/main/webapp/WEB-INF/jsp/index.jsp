<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Факультатив</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background-color: #f4f6f9; }
        .card { border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
        .recommendations { background-color: #e8f4f8; border-left: 5px solid #17a2b8; }
    </style>
</head>
<body>
<%@ include file="_nav.jspf" %>
<div class="container" style="max-width: 820px;">
    <div class="card p-5 text-center">
        <h1 class="mb-3">Система записи на факультативы</h1>
        <p class="text-muted">Преподаватель объявляет запись на курс, студент записывается и учится, по окончании преподаватель ставит оценку, она сохраняется в архиве.</p>

        <sec:authorize access="isAnonymous()">
            <p>Каталог открыт всем. Чтобы записаться на курс, войдите или зарегистрируйтесь.</p>
            <div class="d-flex justify-content-center gap-2 flex-wrap">
                <a href="/courses" class="btn btn-outline-secondary">Каталог курсов</a>
                <a href="/login" class="btn btn-primary">Войти</a>
                <a href="/register" class="btn btn-success">Регистрация</a>
            </div>
        </sec:authorize>

        <sec:authorize access="hasRole('USER')">
            <p class="fw-semibold">Кабинет студента</p>
            <div class="d-flex justify-content-center gap-2 flex-wrap">
                <a href="/courses" class="btn btn-outline-secondary">Каталог курсов</a>
                <a href="/enroll" class="btn btn-primary">Записаться на курс</a>
                <a href="/my" class="btn btn-outline-primary">Мои курсы и оценки</a>
            </div>
        </sec:authorize>

        <sec:authorize access="hasRole('TEACHER')">
            <p class="fw-semibold">Кабинет преподавателя</p>
            <div class="d-flex justify-content-center gap-2 flex-wrap">
                <a href="/teacher/courses" class="btn btn-primary">Мои курсы и оценки</a>
                <a href="/courses" class="btn btn-outline-secondary">Каталог курсов</a>
            </div>
        </sec:authorize>

        <sec:authorize access="hasRole('ADMIN')">
            <p class="fw-semibold">Панель администратора</p>
            <div class="d-flex justify-content-center gap-2 flex-wrap">
                <a href="/courses" class="btn btn-outline-secondary">Курсы</a>
                <a href="/students" class="btn btn-outline-secondary">Студенты</a>
                <a href="/teachers" class="btn btn-outline-secondary">Преподаватели</a>
                <a href="/enrollments" class="btn btn-outline-secondary">Записи и оценки</a>
            </div>
        </sec:authorize>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
