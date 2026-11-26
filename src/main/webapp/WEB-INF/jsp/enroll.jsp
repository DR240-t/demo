<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Запись на курс</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background-color: #f4f6f9; }
        .card { border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
        .recommendations { background-color: #e8f4f8; border-left: 5px solid #17a2b8; }
    </style>
</head>
<body>
<%@ include file="_nav.jspf" %>
<div class="container" style="max-width: 760px;">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3"><a href="/courses" class="btn btn-outline-secondary btn-sm">← Назад</a><nav aria-label="breadcrumb"><ol class="breadcrumb mb-0"><li class="breadcrumb-item"><a href="/">Главная</a></li><li class="breadcrumb-item active" aria-current="page">Запись на курс</li></ol></nav></div>

    <h2 class="mb-4 text-center">Запись на курс</h2>

    <c:if test="${noProfile}">
        <div class="alert alert-warning">Для вашей учётной записи не найден профиль студента. Зарегистрируйтесь заново или обратитесь к администратору.</div>
    </c:if>

    <c:if test="${not noProfile}">
        <div class="card p-4 mb-4">
            <form method="post" action="/enroll">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                <div class="mb-3">
                    <label class="form-label">Курс:</label>
                    <select name="courseId" class="form-select ${not empty error ? 'is-invalid' : ''}" required>
                        <option value="">— выберите курс —</option>
                        <c:forEach var="c" items="${courses}">
                            <c:set var="closed" value="${not empty c.enrollUntil and c.enrollUntil.isBefore(today)}"/>
                            <option value="${c.id}" ${c.id == selectedCourseId ? 'selected' : ''} ${closed ? 'disabled' : ''}>
                                <c:out value="${c.title}"/><c:if test="${not empty c.theme}"> (<c:out value="${c.theme}"/>)</c:if><c:if test="${closed}"> — запись закрыта</c:if>
                            </option>
                        </c:forEach>
                    </select>
                    <div class="invalid-feedback"><c:out value="${message}"/></div>
                </div>
                <button type="submit" class="btn btn-primary w-100">Записаться</button>
            </form>
        </div>
    </c:if>

    <c:if test="${not empty message and empty error}">
        <div class="alert alert-success text-center"><c:out value="${message}"/></div>
    </c:if>

    <c:if test="${not empty recommendations}">
        <div class="card recommendations p-4 mb-4">
            <h5 class="mb-3">Возможно, вас заинтересуют другие курсы по этой теме:</h5>
            <ul class="list-group list-group-flush bg-transparent">
                <c:forEach var="rec" items="${recommendations}">
                    <li class="list-group-item bg-transparent">
                        <a href="/enroll?courseId=${rec.id}" class="fw-bold text-decoration-none"><c:out value="${rec.title}"/></a>
                        <c:if test="${not empty rec.description}"><span class="text-muted"> — <c:out value="${rec.description}"/></span></c:if>
                    </li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <div class="text-center"><a href="/my" class="btn btn-outline-secondary btn-sm">Мои курсы и оценки →</a></div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
