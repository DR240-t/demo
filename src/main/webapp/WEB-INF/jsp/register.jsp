<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Регистрация</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background-color: #f4f6f9; }
        .card { border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
        .recommendations { background-color: #e8f4f8; border-left: 5px solid #17a2b8; }
    </style>
</head>
<body>
<%@ include file="_nav.jspf" %>
<div class="container" style="max-width: 560px;">
    <a href="/" class="btn btn-outline-secondary btn-sm mb-3">← На главную</a>
    <div class="card p-4">
        <h3 class="mb-3 text-center">Регистрация студента</h3>
        <c:if test="${not empty errors.global}">
    <div class="alert alert-danger"><c:out value="${errors.global}"/></div>
</c:if>

        <form method="post" action="/register" id="regForm">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <div class="row g-3">
<div class="col-md-12">
    <label class="form-label">Логин</label>
    <input type="text" name="username" class="form-control ${not empty errors.username ? 'is-invalid' : ''}" value="<c:out value='${form.username}'/>" required minlength="3" maxlength="50" pattern="[A-Za-z0-9_.\-]+" title="Латинские буквы, цифры и символы _ . -">
    <div class="invalid-feedback"><c:out value="${errors.username}"/></div>
</div>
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
<div class="col-md-6">
    <label class="form-label">Пароль (от 6 символов)</label>
    <input type="password" name="password" class="form-control ${not empty errors.password ? 'is-invalid' : ''}" required minlength="6" maxlength="72">
    <div class="invalid-feedback"><c:out value="${errors.password}"/></div>
</div>
<div class="col-md-6">
    <label class="form-label">Повторите пароль</label>
    <input type="password" name="confirmPassword" class="form-control ${not empty errors.confirmPassword ? 'is-invalid' : ''}" required minlength="6" maxlength="72">
    <div class="invalid-feedback"><c:out value="${errors.confirmPassword}"/></div>
</div>

                <div class="col-12"><button type="submit" class="btn btn-success w-100">Зарегистрироваться</button></div>
            </div>
        </form>
        <p class="text-center mt-3 mb-0">Уже есть аккаунт? <a href="/login">Войти</a></p>
    </div>
</div>
<script>
    // клиентская проверка: пароли должны совпадать
    (function () {
        var f = document.getElementById('regForm');
        var p = f.elements['password'], c = f.elements['confirmPassword'];
        function check() { c.setCustomValidity(p.value === c.value ? '' : 'Пароли не совпадают'); }
        p.addEventListener('input', check); c.addEventListener('input', check);
    })();
</script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
