<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es-MX">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Administración de categorías de productos en Mercado Libre ITSON.">
    <meta name="author" content="Equipo Aplicaciones Web ITSON">
    <title>Administrar categorías | Mercado Libre</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/editor.css">
    <link rel="icon" href="${pageContext.request.contextPath}/assets/img/logo.png">
</head>
<body>

    <%@ include file="/WEB-INF/jspf/admin-header.jspf" %>

    <section class="editor-titulo">
        <div class="container">
            <h1>Administrar categorías</h1>
            <p>Crea, renombra o elimina las categorías que clasifican los productos del catálogo.</p>
        </div>
    </section>

    <main class="container editor-layout">

        <section class="panel editor-form" aria-labelledby="cat-form-titulo">
            <div class="panel-cabecera">
                <h2 id="cat-form-titulo">
                    <c:choose>
                        <c:when test="${not empty requestScope.categoriaEditar}">Editar categoría #<c:out value="${categoriaEditar.id}"/></c:when>
                        <c:otherwise>Nueva categoría</c:otherwise>
                    </c:choose>
                </h2>
            </div>

            <div class="panel-cuerpo">
                <c:if test="${not empty sessionScope.mensaje}">
                    <div class="alerta alerta-exito" role="status"><c:out value="${sessionScope.mensaje}"/></div>
                    <c:remove var="mensaje" scope="session"/>
                </c:if>
                <c:if test="${not empty sessionScope.error}">
                    <div class="alerta alerta-error" role="alert"><c:out value="${sessionScope.error}"/></div>
                    <c:remove var="error" scope="session"/>
                </c:if>

                <form action="${pageContext.request.contextPath}/admin/categories" method="post">
                    <c:if test="${not empty categoriaEditar}">
                        <input type="hidden" name="accion" value="update">
                        <input type="hidden" name="id" value="${categoriaEditar.id}">
                    </c:if>

                    <div class="campo">
                        <label for="nombre">Nombre de la categoría</label>
                        <input id="nombre" name="nombre" type="text" maxlength="100" required
                               value="<c:out value='${categoriaEditar.nombre}'/>"
                               placeholder="Ej. Cocina, Hogar, Accesorios">
                    </div>

                    <div class="form-acciones">
                        <button class="btn btn-primary" type="submit">
                            <c:choose>
                                <c:when test="${not empty categoriaEditar}">Actualizar categoría</c:when>
                                <c:otherwise>Guardar categoría</c:otherwise>
                            </c:choose>
                        </button>
                        <a class="btn btn-soft" href="${pageContext.request.contextPath}/admin/categories">Cancelar</a>
                    </div>
                </form>
            </div>
        </section>

        <section class="panel" aria-labelledby="cat-lista-titulo">
            <div class="panel-cabecera">
                <h2 id="cat-lista-titulo">Categorías registradas (<c:out value="${categorias.size()}"/>)</h2>
            </div>
            <div class="tabla-scroll">
                <table class="tabla">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Nombre</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${requestScope.categorias}" var="cat">
                            <tr class="${categoriaEditar.id == cat.id ? 'editando' : ''}">
                                <td class="col-id">${cat.id}</td>
                                <td class="t-titulo"><c:out value="${cat.nombre}"/></td>
                                <td>
                                    <div class="acciones">
                                        <a class="btn btn-soft btn-sm"
                                           href="${pageContext.request.contextPath}/admin/categories?editId=${cat.id}">Editar</a>
                                        <form action="${pageContext.request.contextPath}/admin/categories" method="post">
                                            <input type="hidden" name="accion" value="delete">
                                            <input type="hidden" name="id" value="${cat.id}">
                                            <button class="btn btn-danger-soft btn-sm" type="submit">Eliminar</button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty requestScope.categorias}">
                            <tr>
                                <td colspan="3">No hay categorías registradas.</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </section>
    </main>

    <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
