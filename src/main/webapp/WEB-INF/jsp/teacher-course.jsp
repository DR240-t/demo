<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Студенты курса</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background-color: #f4f6f9; }
        .card { border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
        .recommendations { background-color: #e8f4f8; border-left: 5px solid #17a2b8; }
    </style>
</head>
<body>
<%@ include file="_nav.jspf" %>
<div class="container" style="max-width: 1000px;">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3"><a href="/teacher/courses" class="btn btn-outline-secondary btn-sm">← Назад</a><nav aria-label="breadcrumb"><ol class="breadcrumb mb-0"><li class="breadcrumb-item"><a href="/">Главная</a></li><li class="breadcrumb-item"><a href="/teacher/courses">Мои курсы</a></li><li class="breadcrumb-item active" aria-current="page">Студенты курса</li></ol></nav></div>

    <h2 class="mb-1"><c:out value="${course.title}"/></h2>
    <p class="text-muted mb-4"><c:set var="c" value="${course}"/><c:choose>
    <c:when test="${empty c.enrollUntil}"><span class="badge bg-secondary">без ограничения</span></c:when>
    <c:when test="${c.enrollUntil.isBefore(today)}"><span class="badge bg-danger">закрыта (до ${c.enrollUntil})</span></c:when>
    <c:otherwise><span class="badge bg-success">открыта до ${c.enrollUntil}</span></c:otherwise>
</c:choose></p>

    <div class="card p-4 mb-4">
        <c:choose>
            <c:when test="${empty rows}"><p class="text-muted mb-0">На курс пока никто не записался.</p></c:when>
            <c:otherwise>
                <div class="table-responsive">
                <table class="table table-striped align-middle mb-0">
                    <thead class="table-dark"><tr><th>Студент</th><th>Дата записи</th><th>Статус</th><th style="min-width: 260px;">Оценка</th></tr></thead>
                    <tbody>
                        <c:forEach var="r" items="${rows}">
                            <tr>
                                <td><c:out value="${r.studentName}"/></td>
                                <td>${r.enrollDate}</td>
                                <td><c:choose>
    <c:when test="${r.status == 'passed'}"><span class="badge bg-primary">Пройден</span></c:when>
    <c:otherwise><span class="badge bg-success">Идёт обучение</span></c:otherwise>
</c:choose></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${r.status == 'passed'}">
                                            <span class="badge bg-primary fs-6">${r.grade}</span>
                                            <span class="text-muted small ms-2">выставлена ${r.finishDate}</span>
                                        </c:when>
                                        <c:otherwise>
                                            <form method="post" action="/teacher/enrollments/${r.id}/grade" class="d-flex flex-wrap gap-2">
                                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                                <input type="number" name="grade" min="1" max="10" step="1" required placeholder="1–10" style="width: 100px;"
                                                       class="form-control form-control-sm ${errorEnrollmentId == r.id and not empty errors.grade ? 'is-invalid' : ''}"
                                                       value="<c:if test='${errorEnrollmentId == r.id}'><c:out value='${gradeForm.grade}'/></c:if>">
                                                <button type="submit" class="btn btn-success btn-sm">Поставить оценку</button>
                                                <c:if test="${errorEnrollmentId == r.id}">
                                                    <div class="invalid-feedback w-100"><c:out value="${errors.grade}"/></div>
                                                </c:if>
                                            </form>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
                </div>
                <p class="small text-muted mt-3 mb-0">После выставления оценки запись получает статус «Пройден» и попадает в архив студента.</p>
            </c:otherwise>
        </c:choose>
    </div>
    <a href="/teacher/courses" class="btn btn-outline-secondary">← К моим курсам</a>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
