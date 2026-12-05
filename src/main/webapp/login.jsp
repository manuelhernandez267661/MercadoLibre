<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es-MX">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Inicio de sesión clásico para administradores y clientes de Mercado Libre ITSON.">
    <meta name="author" content="Equipo Aplicaciones Web ITSON">
    <title>Acceso clásico | Mercado Libre</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css">
    <link rel="icon" href="${pageContext.request.contextPath}/assets/img/logo.png">
</head>
<body class="auth">

    <header class="auth-header">
        <div class="container auth-header-inner">
            <a class="brand" href="${pageContext.request.contextPath}/index.html" aria-label="Mercado Libre, volver al inicio">
                <img src="${pageContext.request.contextPath}/assets/img/logo.png" alt="Logotipo de Mercado Libre">
                <span class="brand-name">mercado<small>libre</small></span>
            </a>
            <nav aria-label="Navegación de acceso">
                <a href="${pageContext.request.contextPath}/index.html">Portal público</a>
                <a href="${pageContext.request.contextPath}/login.html">Acceso moderno (JWT)</a>
            </nav>
        </div>
    </header>

    <main class="auth-main">
        <section class="auth-lado" aria-label="Información del panel de administración">
            <h1>Panel de administración clásico</h1>
            <p>Inicia sesión con tu cuenta para gestionar productos, categorías y pedidos mediante Servlets y JSP.</p>
            <ul>
                <li>Control de sesión y rol mediante filtros Jakarta EE</li>
                <li>Gestión completa de catálogo e imágenes</li>
                <li>Consulta de pedidos y detalle de artículos</li>
            </ul>
        </section>

        <section class="auth-card" aria-labelledby="login-titulo">
            <h2 id="login-titulo">Inicia sesión</h2>
            <p class="sub">Usa tu correo electrónico y contraseña registrados.</p>

            <c:if test="${not empty requestScope.error}">
                <div class="alerta alerta-error" role="alert">
                    <c:out value="${requestScope.error}"/>
                </div>
            </c:if>
            <c:if test="${not empty sessionScope.mensaje}">
                <div class="alerta alerta-exito" role="status">
                    <c:out value="${sessionScope.mensaje}"/>
                </div>
                <c:remove var="mensaje" scope="session"/>
            </c:if>

            <form action="${pageContext.request.contextPath}/login" method="post">
                <div class="campo">
                    <label for="email">Correo electrónico</label>
                    <input id="email" name="email" type="email" autocomplete="email" required
                           placeholder="admin@mercadolibre.test">
                </div>

                <div class="campo">
                    <label for="password">Contraseña</label>
                    <input id="password" name="password" type="password" autocomplete="current-password"
                           minlength="6" required>
                </div>

                <button class="btn btn-primary btn-block" type="submit">Ingresar al panel</button>
            </form>

            <p class="auth-pie">
                ¿Eres cliente nuevo? <a href="${pageContext.request.contextPath}/login.html#registro">Crea tu cuenta en el portal</a>
            </p>
        </section>
    </main>

    <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
