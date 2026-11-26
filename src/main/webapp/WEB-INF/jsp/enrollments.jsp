<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Записи и оценки</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background-color: #f4f6f9; }
        .card { border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
        .recommendations { background-color: #e8f4f8; border-left: 5px solid #17a2b8; }
    </style>
</head>
<body>
<%@ include file="_nav.jspf" %>
<div class="container">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3"><a href="/" class="btn btn-outline-secondary btn-sm">← Назад</a><nav aria-label="breadcrumb"><ol class="breadcrumb mb-0"><li class="breadcrumb-item"><a href="/">Главная</a></li><li class="breadcrumb-item active" aria-current="page">Записи и оценки</li></ol></nav></div>

    <h2 class="mb-4">Записи на курсы и оценки (архив)</h2>

    <div class="card p-4 mb-4">
        <h5 class="mb-3">Записать студента на курс</h5>
        <c:if test="${not empty errors.global}">
    <div class="alert alert-danger"><c:out value="${errors.global}"/></div>
</c:if>

        <form method="post" action="/enrollments">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <div class="row g-3">
<div class="col-md-5">
    <label class="form-label">Студент</label>
    <select name="studentId" class="form-select ${not empty noerr.studentId ? 'is-invalid' : ''}" required>
        <option value="">— выберите студента —</option>
        <c:forEach var="s" items="${students}">
            <option value="${s.id}"><c:out value="${s.lastName} ${s.firstName}"/></option>
        </c:forEach>
    </select>
    <div class="invalid-feedback"><c:out value="${noerr.studentId}"/></div>
</div>
<div class="col-md-5">
    <label class="form-label">Курс</label>
    <select name="courseId" class="form-select ${not empty noerr.courseId ? 'is-invalid' : ''}" required>
        <option value="">— выберите курс —</option>
        <c:forEach var="c" items="${courses}">
            <option value="${c.id}"><c:out value="${c.title}"/></option>
        </c:forEach>
    </select>
    <div class="invalid-feedback"><c:out value="${noerr.courseId}"/></div>
</div>

                <div class="col-md-2 d-flex align-items-end"><button type="submit" class="btn btn-primary w-100">Записать</button></div>
            </div>
        </form>
    </div>

    <div class="card p-4">
        <c:choose>
            <c:when test="${empty rows}"><p class="text-muted mb-0">Записей пока нет.</p></c:when>
            <c:otherwise>
                <div class="table-responsive">
                <table class="table table-striped table-hover align-middle mb-0">
                    <thead class="table-dark"><tr><th>№</th><th>Студент</th><th>Курс</th><th>Дата записи</th><th>Статус</th><th>Оценка</th><th>Завершён</th><th></th></tr></thead>
                    <tbody>
                        <c:forEach var="r" items="${rows}">
                            <tr>
                                <td>${r.id}</td>
                                <td><c:out value="${r.studentName}"/></td>
                                <td><c:out value="${r.courseTitle}"/></td>
                                <td>${r.enrollDate}</td>
                                <td><c:choose>
    <c:when test="${r.status == 'passed'}"><span class="badge bg-primary">Пройден</span></c:when>
    <c:otherwise><span class="badge bg-success">Идёт обучение</span></c:otherwise>
</c:choose></td>
                                <td><c:if test="${not empty r.grade}"><strong>${r.grade}</strong></c:if></td>
                                <td>${r.finishDate}</td>
                                <td class="text-end text-nowrap">
                                    <a href="/enrollments/${r.id}/edit" class="btn btn-outline-primary btn-sm">Изменить</a>
                                    <form method="post" action="/enrollments/${r.id}/delete" class="d-inline" onsubmit="return confirm('Удалить запись (и оценку из архива)?');">
    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
    <button type="submit" class="btn btn-outline-danger btn-sm">Удалить</button>
</form>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
