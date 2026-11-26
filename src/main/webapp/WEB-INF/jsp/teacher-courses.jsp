<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Мои курсы (преподаватель)</title>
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
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3"><a href="/" class="btn btn-outline-secondary btn-sm">← Назад</a><nav aria-label="breadcrumb"><ol class="breadcrumb mb-0"><li class="breadcrumb-item"><a href="/">Главная</a></li><li class="breadcrumb-item active" aria-current="page">Мои курсы</li></ol></nav></div>

    <h2 class="mb-4">Мои курсы</h2>

    <c:choose>
        <c:when test="${noProfile}">
            <div class="alert alert-warning">Для вашей учётной записи не найден профиль преподавателя. Обратитесь к администратору.</div>
        </c:when>
        <c:otherwise>
            <p class="text-muted">Преподаватель: <strong><c:out value="${teacher.lastName} ${teacher.firstName}"/></strong>, <c:out value="${teacher.subject}"/></p>

            <div class="card p-4 mb-4">
                <h5 class="mb-3">Объявить запись на курс</h5>
                <c:if test="${not empty errors.global}">
    <div class="alert alert-danger"><c:out value="${errors.global}"/></div>
</c:if>

                <form method="post" action="/teacher/courses">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    <div class="row g-3">
<div class="col-md-5">
    <label class="form-label">Название</label>
    <input type="text" name="title" class="form-control ${not empty errors.title ? 'is-invalid' : ''}" value="<c:out value='${form.title}'/>" required maxlength="100">
    <div class="invalid-feedback"><c:out value="${errors.title}"/></div>
</div>
<div class="col-md-3">
    <label class="form-label">Тема</label>
    <input type="text" name="theme" class="form-control ${not empty errors.theme ? 'is-invalid' : ''}" value="<c:out value='${form.theme}'/>" maxlength="100">
    <div class="invalid-feedback"><c:out value="${errors.theme}"/></div>
</div>
<div class="col-md-4">
    <label class="form-label">Запись открыта до</label>
    <input type="date" name="enrollUntil" class="form-control ${not empty errors.enrollUntil ? 'is-invalid' : ''}" value="<c:out value='${form.enrollUntil}'/>" required min="${today}">
    <div class="invalid-feedback"><c:out value="${errors.enrollUntil}"/></div>
</div>
<div class="col-md-12">
    <label class="form-label">Описание</label>
    <textarea name="description" rows="2" class="form-control ${not empty errors.description ? 'is-invalid' : ''}" maxlength="2000"><c:out value="${form.description}"/></textarea>
    <div class="invalid-feedback"><c:out value="${errors.description}"/></div>
</div>

                        <div class="col-12"><button type="submit" class="btn btn-primary">Объявить запись</button></div>
                    </div>
                </form>
            </div>

            <div class="card p-4">
                <c:choose>
                    <c:when test="${empty courses}"><p class="text-muted mb-0">У вас пока нет курсов. Объявите первый выше.</p></c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                        <table class="table table-striped table-hover align-middle mb-0">
                            <thead class="table-dark"><tr><th>Название</th><th>Тема</th><th>Запись</th><th></th></tr></thead>
                            <tbody>
                                <c:forEach var="c" items="${courses}">
                                    <tr>
                                        <td><c:out value="${c.title}"/></td>
                                        <td><c:out value="${c.theme}"/></td>
                                        <td><c:choose>
    <c:when test="${empty c.enrollUntil}"><span class="badge bg-secondary">без ограничения</span></c:when>
    <c:when test="${c.enrollUntil.isBefore(today)}"><span class="badge bg-danger">закрыта (до ${c.enrollUntil})</span></c:when>
    <c:otherwise><span class="badge bg-success">открыта до ${c.enrollUntil}</span></c:otherwise>
</c:choose></td>
                                        <td class="text-end"><a href="/teacher/courses/${c.id}" class="btn btn-primary btn-sm">Студенты и оценки</a></td>
                                    </tr>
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
