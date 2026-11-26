<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Редактирование студента</title>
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
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3"><a href="/students" class="btn btn-outline-secondary btn-sm">← Назад</a><nav aria-label="breadcrumb"><ol class="breadcrumb mb-0"><li class="breadcrumb-item"><a href="/">Главная</a></li><li class="breadcrumb-item"><a href="/students">Студенты</a></li><li class="breadcrumb-item active" aria-current="page">Редактирование</li></ol></nav></div>

    <div class="card p-4">
        <h4 class="mb-3">Студент #${student.id}</h4>
        <c:if test="${not empty errors.global}">
    <div class="alert alert-danger"><c:out value="${errors.global}"/></div>
</c:if>

        <form method="post" action="/students/${student.id}/edit">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <div class="row g-3">
<div class="col-md-6">
    <label class="form-label">Имя</label>
    <input type="text" name="firstName" class="form-control ${not empty errors.firstName ? 'is-invalid' : ''}" value="<c:out value='${form.firstName}'/>" required maxlength="50">
    <div class="invalid-feedback"><c:out value="${errors.firstName}"/></div>
</div>
<div class="col-md-6">
    <label class="form-label">Фамилия</label>
    <input type="text" name="lastName" class="form-control ${not empty errors.lastName ? 'is-invalid' : ''}" value="<c:out value='${form.lastName}'/>" required maxlength="50">
    <div class="invalid-feedback"><c:out value="${errors.lastName}"/></div>
</div>
<div class="col-md-12">
    <label class="form-label">Email</label>
    <input type="email" name="email" class="form-control ${not empty errors.email ? 'is-invalid' : ''}" value="<c:out value='${form.email}'/>" required maxlength="100">
    <div class="invalid-feedback"><c:out value="${errors.email}"/></div>
</div>

                <div class="col-12 d-flex gap-2">
                    <button type="submit" class="btn btn-primary">Сохранить</button>
                    <a href="/students" class="btn btn-outline-secondary">← Назад к списку</a>
                </div>
            </div>
        </form>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
