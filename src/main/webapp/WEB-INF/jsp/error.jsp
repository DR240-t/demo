<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Ошибка</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style> body { background-color: #f4f6f9; } .card { border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.05); } </style>
</head>
<body>
<%@ include file="_nav.jspf" %>
<div class="container" style="max-width: 600px;">
    <div class="card p-5 text-center">
        <h1 class="display-4 text-danger">${status}</h1>
        <c:choose>
            <c:when test="${status == 404}">
                <h4 class="mb-3">Страница не найдена</h4>
                <p class="text-muted">Такой страницы нет. Проверьте адрес или вернитесь на главную.</p>
            </c:when>
            <c:when test="${status == 403}">
                <h4 class="mb-3">Доступ запрещён</h4>
                <p class="text-muted">У вас недостаточно прав для просмотра этой страницы.</p>
            </c:when>
            <c:otherwise>
                <h4 class="mb-3">Что-то пошло не так</h4>
                <p class="text-muted">На сервере произошла ошибка. Попробуйте повторить действие или вернитесь назад.</p>
            </c:otherwise>
        </c:choose>
        <div class="d-flex justify-content-center gap-2">
            <a href="/" class="btn btn-primary">На главную</a>
            <a href="javascript:history.back()" class="btn btn-outline-secondary">Назад</a>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
