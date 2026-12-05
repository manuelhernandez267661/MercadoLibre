<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="es-MX">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Listado y gestión de pedidos con detalle de productos en Mercado Libre ITSON.">
    <meta name="author" content="Equipo Aplicaciones Web ITSON">
    <title>Pedidos | Mercado Libre</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/editor.css">
    <link rel="icon" href="${pageContext.request.contextPath}/assets/img/logo.png">
</head>
<body>

    <%@ include file="/WEB-INF/jspf/admin-header.jspf" %>

    <section class="editor-titulo">
        <div class="container">
            <h1>Pedidos de clientes</h1>
            <p>Consulta la relación de pedidos con los productos adquiridos y actualiza su estado.</p>
        </div>
    </section>

    <main class="container editor-single">
        <section class="panel" aria-labelledby="pedidos-titulo">
            <div class="panel-cabecera">
                <h2 id="pedidos-titulo">Historial de pedidos (<c:out value="${pedidos.size()}"/>)</h2>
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

                <div class="tabla-scroll">
                    <table class="tabla">
                        <thead>
                            <tr>
                                <th>Pedido</th>
                                <th>Cliente</th>
                                <th>Fecha</th>
                                <th>Productos (1:N)</th>
                                <th>Total</th>
                                <th>Estado</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${requestScope.pedidos}" var="ped">
                                <tr>
                                    <td class="col-id">#${ped.id}</td>
                                    <td><c:out value="${ped.clienteNombre}"/></td>
                                    <td><fmt:formatDate value="${ped.fechaCreacion}" pattern="dd/MM/yyyy HH:mm"/></td>
                                    <td>
                                        <ul class="pedido-items-lista">
                                            <c:forEach items="${ped.items}" var="item">
                                                <li>
                                                    <strong><c:out value="${item.productoNombre}"/></strong>
                                                    × ${item.cantidad}
                                                    ($<fmt:formatNumber value="${item.precio}" minFractionDigits="2" maxFractionDigits="2"/>)
                                                </li>
                                            </c:forEach>
                                        </ul>
                                    </td>
                                    <td class="t-precio">
                                        $<fmt:formatNumber value="${ped.total}" minFractionDigits="2" maxFractionDigits="2"/>
                                    </td>
                                    <td>
                                        <form class="acciones" action="${pageContext.request.contextPath}/admin/orders" method="post">
                                            <input type="hidden" name="id" value="${ped.id}">
                                            <label class="sr-only" for="estado-${ped.id}">Estado del pedido ${ped.id}</label>
                                            <select id="estado-${ped.id}" name="estado">
                                                <option value="pendiente" ${ped.estado == 'pendiente' ? 'selected' : ''}>pendiente</option>
                                                <option value="enviado" ${ped.estado == 'enviado' ? 'selected' : ''}>enviado</option>
                                                <option value="entregado" ${ped.estado == 'entregado' ? 'selected' : ''}>entregado</option>
                                                <option value="cancelado" ${ped.estado == 'cancelado' ? 'selected' : ''}>cancelado</option>
                                            </select>
                                            <button class="btn btn-soft btn-sm" type="submit">Guardar</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty requestScope.pedidos}">
                                <tr>
                                    <td colspan="6">Aún no se han realizado pedidos desde el portal público.</td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </section>
    </main>

    <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
