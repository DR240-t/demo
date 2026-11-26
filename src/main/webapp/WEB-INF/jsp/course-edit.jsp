<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Редактирование курса</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background-color: #f4f6f9; }
        .card { border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
        .recommendations { background-color: #e8f4f8; border-left: 5px solid #17a2b8; }
    </style>
</head>
<body>
<%@ include file="_nav.jspf" %>
<div class="container" style="max-width: 900px;">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3"><a href="/courses" class="btn btn-outline-secondary btn-sm">← Назад</a><nav aria-label="breadcrumb"><ol class="breadcrumb mb-0"><li class="breadcrumb-item"><a href="/">Главная</a></li><li class="breadcrumb-item"><a href="/courses">Каталог курсов</a></li><li class="breadcrumb-item active" aria-current="page">Редактирование курса</li></ol></nav></div>

    <div class="card p-4">
        <h4 class="mb-3">Курс: <c:out value="${course.title}"/></h4>
        <c:if test="${not empty errors.global}">
    <div class="alert alert-danger"><c:out value="${errors.global}"/></div>
</c:if>

        <form method="post" action="/courses/${course.id}/edit">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <div class="row g-3">
<div class="col-md-6">
    <label class="form-label">Название</label>
    <input type="text" name="title" class="form-control ${not empty errors.title ? 'is-invalid' : ''}" value="<c:out value='${form.title}'/>" required maxlength="100">
    <div class="invalid-feedback"><c:out value="${errors.title}"/></div>
</div>
<div class="col-md-3">
    <label class="form-label">Тема</label>
    <input type="text" name="theme" class="form-control ${not empty errors.theme ? 'is-invalid' : ''}" value="<c:out value='${form.theme}'/>" maxlength="100">
    <div class="invalid-feedback"><c:out value="${errors.theme}"/></div>
</div>
<div class="col-md-3">
    <label class="form-label">Запись открыта до</label>
    <input type="date" name="enrollUntil" class="form-control ${not empty errors.enrollUntil ? 'is-invalid' : ''}" value="<c:out value='${form.enrollUntil}'/>" required>
    <div class="invalid-feedback"><c:out value="${errors.enrollUntil}"/></div>
</div>
<div class="col-md-6">
    <label class="form-label">Преподаватель</label>
    <select name="teacherId" class="form-select ${not empty errors.teacherId ? 'is-invalid' : ''}" required>
        <option value="">— выберите —</option>
        <c:forEach var="t" items="${teachers}">
            <option value="${t.id}" ${t.id == form.teacherId ? 'selected' : ''}><c:out value="${t.lastName} ${t.firstName}"/></option>
        </c:forEach>
    </select>
    <div class="invalid-feedback"><c:out value="${errors.teacherId}"/></div>
</div>
<div class="col-md-12">
    <label class="form-label">Описание</label>
    <textarea name="description" rows="2" class="form-control ${not empty errors.description ? 'is-invalid' : ''}" maxlength="2000"><c:out value="${form.description}"/></textarea>
    <div class="invalid-feedback"><c:out value="${errors.description}"/></div>
</div>

                <div class="col-12 d-flex gap-2">
                    <button type="submit" class="btn btn-primary">Сохранить</button>
                    <a href="/courses" class="btn btn-outline-secondary">← Назад к каталогу</a>
                </div>
            </div>
        </form>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
