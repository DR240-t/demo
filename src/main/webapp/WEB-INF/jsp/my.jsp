<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Мои курсы</title>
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
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3"><a href="/" class="btn btn-outline-secondary btn-sm">← Назад</a><nav aria-label="breadcrumb"><ol class="breadcrumb mb-0"><li class="breadcrumb-item"><a href="/">Главная</a></li><li class="breadcrumb-item active" aria-current="page">Мои курсы и оценки</li></ol></nav></div>

    <h2 class="mb-4">Мои курсы и оценки</h2>

    <c:choose>
        <c:when test="${noProfile}">
            <div class="alert alert-warning">Для вашей учётной записи не найден профиль студента.</div>
        </c:when>
        <c:otherwise>
            <p class="text-muted">Студент: <strong><c:out value="${student.lastName} ${student.firstName}"/></strong> (<c:out value="${student.email}"/>)</p>

            <div class="card p-4 mb-4">
                <h5 class="mb-3">Идёт обучение</h5>
                <c:choose>
                    <c:when test="${empty active}">
                        <p class="text-muted mb-2">Вы пока не записаны ни на один курс.</p>
                        <div><a href="/courses" class="btn btn-primary btn-sm">Выбрать курс</a></div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                        <table class="table table-striped align-middle mb-0">
                            <thead class="table-dark"><tr><th>Курс</th><th>Дата записи</th><th>Статус</th></tr></thead>
                            <tbody>
                                <c:forEach var="r" items="${active}">
                                    <tr><td><c:out value="${r.courseTitle}"/></td><td>${r.enrollDate}</td><td><span class="badge bg-success">Идёт обучение</span></td></tr>
                                </c:forEach>
                            </tbody>
                        </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="card p-4">
                <h5 class="mb-3">Архив: пройденные курсы
                    <c:if test="${not empty average}"><small class="text-muted"> — средний балл ${average}</small></c:if>
                </h5>
                <c:choose>
                    <c:when test="${empty archive}"><p class="text-muted mb-0">Пока нет завершённых курсов.</p></c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                        <table class="table table-striped align-middle mb-0">
                            <thead class="table-dark"><tr><th>Курс</th><th>Дата записи</th><th>Завершён</th><th>Оценка</th></tr></thead>
                            <tbody>
                                <c:forEach var="r" items="${archive}">
                                    <tr><td><c:out value="${r.courseTitle}"/></td><td>${r.enrollDate}</td><td>${r.finishDate}</td><td><span class="badge bg-primary fs-6">${r.grade}</span></td></tr>
                                </c:forEach>
                            </tbody>
                        </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </c:otherwise>
    </c:choose>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
