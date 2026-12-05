<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="es-MX">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Error interno del servidor (500) en Mercado Libre ITSON.">
    <title>500 — Error del servidor | Mercado Libre</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css">
    <link rel="icon" href="${pageContext.request.contextPath}/assets/img/logo.png">
</head>
<body class="auth">
    <header class="auth-header">
        <div class="container auth-header-inner">
            <a class="brand" href="${pageContext.request.contextPath}/index.html">
                <img src="${pageContext.request.contextPath}/assets/img/logo.png" alt="Logotipo de Mercado Libre">
                <span class="brand-name">mercado<small>libre</small></span>
            </a>
        </div>
    </header>

    <main class="container" style="padding: 48px 16px;">
        <section class="panel" aria-labelledby="error-500-titulo">
            <div class="panel-cabecera">
                <h1 id="error-500-titulo">Error 500 — Error interno del servidor</h1>
            </div>
            <div class="panel-cuerpo">
                <p>Ocurrió un problema inesperado al procesar tu solicitud. Verifica la conexión a la base de datos e inténtalo de nuevo.</p>
                <p style="margin-top: 16px;">
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/index.html">Volver al inicio</a>
                </p>
            </div>
        </section>
    </main>

    <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
