<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Редактирование записи</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background-color: #f4f6f9; }
        .card { border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
        .recommendations { background-color: #e8f4f8; border-left: 5px solid #17a2b8; }
    </style>
</head>
<body>
<%@ include file="_nav.jspf" %>
<div class="container" style="max-width: 720px;">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3"><a href="/enrollments" class="btn btn-outline-secondary btn-sm">← Назад</a><nav aria-label="breadcrumb"><ol class="breadcrumb mb-0"><li class="breadcrumb-item"><a href="/">Главная</a></li><li class="breadcrumb-item"><a href="/enrollments">Записи и оценки</a></li><li class="breadcrumb-item active" aria-current="page">Редактирование записи</li></ol></nav></div>

    <div class="card p-4">
        <h4 class="mb-1">Запись №${row.id}</h4>
        <p class="text-muted"><c:out value="${row.studentName}"/> — <c:out value="${row.courseTitle}"/> (запись от ${row.enrollDate})</p>
        <c:if test="${not empty errors.global}">
    <div class="alert alert-danger"><c:out value="${errors.global}"/></div>
</c:if>

        <form method="post" action="/enrollments/${row.id}/edit">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <div class="row g-3">
<div class="col-md-6">
    <label class="form-label">Статус</label>
    <select name="status" class="form-select ${not empty errors.status ? 'is-invalid' : ''}" required>
        <option value="active" ${form.status == 'active' ? 'selected' : ''}>active — идёт обучение</option>
        <option value="passed" ${form.status == 'passed' ? 'selected' : ''}>passed — пройден (нужна оценка)</option>
    </select>
    <div class="invalid-feedback"><c:out value="${errors.status}"/></div>
</div>
<div class="col-md-6">
    <label class="form-label">Оценка (1–10)</label>
    <input type="number" name="grade" class="form-control ${not empty errors.grade ? 'is-invalid' : ''}" value="<c:out value='${form.grade}'/>" min="1" max="10" step="1">
    <div class="invalid-feedback"><c:out value="${errors.grade}"/></div>
</div>

                <div class="col-12"><p class="small text-muted mb-0">Статус «active» удаляет оценку из архива. Для «passed» оценка обязательна.</p></div>
                <div class="col-12 d-flex gap-2">
                    <button type="submit" class="btn btn-primary">Сохранить</button>
                    <a href="/enrollments" class="btn btn-outline-secondary">← Назад к записям</a>
                </div>
            </div>
        </form>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
