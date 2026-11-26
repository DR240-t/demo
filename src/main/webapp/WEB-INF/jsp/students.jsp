<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Студенты</title>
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
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3"><a href="/" class="btn btn-outline-secondary btn-sm">← Назад</a><nav aria-label="breadcrumb"><ol class="breadcrumb mb-0"><li class="breadcrumb-item"><a href="/">Главная</a></li><li class="breadcrumb-item active" aria-current="page">Студенты</li></ol></nav></div>

    <h2 class="mb-4">Студенты</h2>

    <div class="card p-4 mb-4">
        <h5 class="mb-3">Добавить студента</h5>
        <c:if test="${not empty errors.global}">
    <div class="alert alert-danger"><c:out value="${errors.global}"/></div>
</c:if>

        <form method="post" action="/students">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <div class="row g-3 align-items-start">
<div class="col-md-3">
    <label class="form-label">Имя</label>
    <input type="text" name="firstName" class="form-control ${not empty errors.firstName ? 'is-invalid' : ''}" value="<c:out value='${form.firstName}'/>" required maxlength="50">
    <div class="invalid-feedback"><c:out value="${errors.firstName}"/></div>
</div>
<div class="col-md-3">
    <label class="form-label">Фамилия</label>
    <input type="text" name="lastName" class="form-control ${not empty errors.lastName ? 'is-invalid' : ''}" value="<c:out value='${form.lastName}'/>" required maxlength="50">
    <div class="invalid-feedback"><c:out value="${errors.lastName}"/></div>
</div>
<div class="col-md-4">
    <label class="form-label">Email</label>
    <input type="email" name="email" class="form-control ${not empty errors.email ? 'is-invalid' : ''}" value="<c:out value='${form.email}'/>" required maxlength="100">
    <div class="invalid-feedback"><c:out value="${errors.email}"/></div>
</div>

                <div class="col-md-2 d-flex align-items-end" style="padding-top: 32px;"><button type="submit" class="btn btn-primary w-100">Добавить</button></div>
            </div>
        </form>
    </div>

    <div class="card p-4">
        <div class="table-responsive">
        <table class="table table-striped table-hover align-middle mb-0">
            <thead class="table-dark">
                <tr><th>ID</th><th>Фамилия</th><th>Имя</th><th>Email</th><th>Аккаунт</th><th></th></tr>
            </thead>
            <tbody>
                <c:forEach var="s" items="${students}">
                    <tr>
                        <td>${s.id}</td>
                        <td><c:out value="${s.lastName}"/></td>
                        <td><c:out value="${s.firstName}"/></td>
                        <td><c:out value="${s.email}"/></td>
                        <td><c:choose><c:when test="${not empty s.userId}"><span class="badge bg-success">есть</span></c:when><c:otherwise><span class="badge bg-secondary">нет</span></c:otherwise></c:choose></td>
                        <td class="text-end text-nowrap">
                            <a href="/students/${s.id}/courses" class="btn btn-outline-secondary btn-sm">Курсы и оценки</a>
                            <a href="/students/${s.id}/edit" class="btn btn-outline-primary btn-sm">Изменить</a>
                            <form method="post" action="/students/${s.id}/delete" class="d-inline" onsubmit="return confirm('Удалить студента вместе с его записями и учётной записью?');">
    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
    <button type="submit" class="btn btn-outline-danger btn-sm">Удалить</button>
</form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
