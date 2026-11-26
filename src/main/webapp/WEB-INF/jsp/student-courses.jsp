<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Курсы студента</title>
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
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3"><a href="/students" class="btn btn-outline-secondary btn-sm">← Назад</a><nav aria-label="breadcrumb"><ol class="breadcrumb mb-0"><li class="breadcrumb-item"><a href="/">Главная</a></li><li class="breadcrumb-item"><a href="/students">Студенты</a></li><li class="breadcrumb-item active" aria-current="page">Курсы студента</li></ol></nav></div>

    <h2 class="mb-4">
        <c:out value="${student.lastName} ${student.firstName}"/>
        <small class="text-muted fs-5">(<c:out value="${student.email}"/>)</small>
    </h2>

    <div class="card p-4 mb-4">
        <c:choose>
            <c:when test="${empty rows}"><p class="text-muted mb-0">Студент пока не записан ни на один курс.</p></c:when>
            <c:otherwise>
                <div class="table-responsive">
                <table class="table table-striped align-middle mb-0">
                    <thead class="table-dark"><tr><th>№</th><th>Курс</th><th>Дата записи</th><th>Статус</th><th>Оценка</th><th>Завершён</th></tr></thead>
                    <tbody>
                        <c:forEach var="r" items="${rows}">
                            <tr>
                                <td>${r.id}</td>
                                <td><c:out value="${r.courseTitle}"/></td>
                                <td>${r.enrollDate}</td>
                                <td><c:choose>
    <c:when test="${r.status == 'passed'}"><span class="badge bg-primary">Пройден</span></c:when>
    <c:otherwise><span class="badge bg-success">Идёт обучение</span></c:otherwise>
</c:choose></td>
                                <td><c:if test="${not empty r.grade}"><strong>${r.grade}</strong></c:if></td>
                                <td>${r.finishDate}</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
    <a href="/students" class="btn btn-outline-secondary">← К списку студентов</a>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
