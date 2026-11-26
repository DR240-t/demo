<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Редактирование преподавателя</title>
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
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3"><a href="/teachers" class="btn btn-outline-secondary btn-sm">← Назад</a><nav aria-label="breadcrumb"><ol class="breadcrumb mb-0"><li class="breadcrumb-item"><a href="/">Главная</a></li><li class="breadcrumb-item"><a href="/teachers">Преподаватели</a></li><li class="breadcrumb-item active" aria-current="page">Редактирование</li></ol></nav></div>

    <div class="card p-4 mb-4">
        <h4 class="mb-3">Преподаватель #${teacher.id}</h4>
        <c:if test="${not empty errors.global}">
    <div class="alert alert-danger"><c:out value="${errors.global}"/></div>
</c:if>

        <form method="post" action="/teachers/${teacher.id}/edit">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <div class="row g-3">
<div class="col-md-4">
    <label class="form-label">Имя</label>
    <input type="text" name="firstName" class="form-control ${not empty errors.firstName ? 'is-invalid' : ''}" value="<c:out value='${form.firstName}'/>" required maxlength="50">
    <div class="invalid-feedback"><c:out value="${errors.firstName}"/></div>
</div>
<div class="col-md-4">
    <label class="form-label">Фамилия</label>
    <input type="text" name="lastName" class="form-control ${not empty errors.lastName ? 'is-invalid' : ''}" value="<c:out value='${form.lastName}'/>" required maxlength="50">
    <div class="invalid-feedback"><c:out value="${errors.lastName}"/></div>
</div>
<div class="col-md-4">
    <label class="form-label">Предмет</label>
    <input type="text" name="subject" class="form-control ${not empty errors.subject ? 'is-invalid' : ''}" value="<c:out value='${form.subject}'/>" required maxlength="100">
    <div class="invalid-feedback"><c:out value="${errors.subject}"/></div>
</div>

                <div class="col-12 d-flex gap-2">
                    <button type="submit" class="btn btn-primary">Сохранить</button>
                    <a href="/teachers" class="btn btn-outline-secondary">← Назад к списку</a>
                </div>
            </div>
        </form>
    </div>

    <div class="card p-4">
        <h5 class="mb-3">Учётная запись</h5>
        <c:choose>
            <c:when test="${not empty teacher.userId}">
                <p class="mb-0 text-success">Учётная запись создана, преподаватель может входить в систему.</p>
            </c:when>
            <c:otherwise>
                <p class="text-muted">У преподавателя пока нет учётной записи. Создайте её, чтобы он мог входить и ставить оценки.</p>
                <c:if test="${not empty accountErrors.global}">
    <div class="alert alert-danger"><c:out value="${accountErrors.global}"/></div>
</c:if>

                <form method="post" action="/teachers/${teacher.id}/account">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    <div class="row g-3">
<div class="col-md-4">
    <label class="form-label">Логин</label>
    <input type="text" name="username" class="form-control ${not empty accountErrors.username ? 'is-invalid' : ''}" value="<c:out value='${accountForm.username}'/>" required minlength="3" maxlength="50" pattern="[A-Za-z0-9_.\-]+" title="Латинские буквы, цифры и символы _ . -">
    <div class="invalid-feedback"><c:out value="${accountErrors.username}"/></div>
</div>
<div class="col-md-4">
    <label class="form-label">Email</label>
    <input type="email" name="email" class="form-control ${not empty accountErrors.email ? 'is-invalid' : ''}" value="<c:out value='${accountForm.email}'/>" required maxlength="100">
    <div class="invalid-feedback"><c:out value="${accountErrors.email}"/></div>
</div>
<div class="col-md-4">
    <label class="form-label">Пароль (от 6 символов)</label>
    <input type="password" name="password" class="form-control ${not empty accountErrors.password ? 'is-invalid' : ''}" required minlength="6" maxlength="72">
    <div class="invalid-feedback"><c:out value="${accountErrors.password}"/></div>
</div>

                        <div class="col-12"><button type="submit" class="btn btn-success">Создать учётную запись</button></div>
                    </div>
                </form>
            </c:otherwise>
        </c:choose>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
