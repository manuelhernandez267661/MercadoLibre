<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="es-MX">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Administración de productos: crear, editar, eliminar y cargar imágenes.">
    <meta name="author" content="Equipo Aplicaciones Web ITSON">
    <title>Administrar productos | Mercado Libre</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/editor.css">
    <link rel="icon" href="${pageContext.request.contextPath}/assets/img/logo.png">
</head>
<body>

    <%@ include file="/WEB-INF/jspf/admin-header.jspf" %>

    <section class="editor-titulo">
        <div class="container">
            <h1>Administrar productos</h1>
            <p>Agrega, actualiza o elimina los productos publicados en la tienda y carga sus imágenes.</p>
        </div>
    </section>

    <main class="container editor-layout">

        <section class="panel editor-form" aria-labelledby="form-titulo">
            <div class="panel-cabecera">
                <h2 id="form-titulo">
                    <c:choose>
                        <c:when test="${not empty requestScope.productoEditar}">Editar producto #<c:out value="${productoEditar.id}"/></c:when>
                        <c:otherwise>Nuevo producto</c:otherwise>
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

                <form id="form-producto"
                      action="${pageContext.request.contextPath}/admin/products"
                      method="post"
                      enctype="multipart/form-data">
                    <c:if test="${not empty productoEditar}">
                        <input type="hidden" name="accion" value="update">
                        <input type="hidden" name="id" value="${productoEditar.id}">
                        <input type="hidden" name="imagenActual" value="${productoEditar.imagen}">
                    </c:if>

                    <div class="vista-previa">
                        <c:choose>
                            <c:when test="${not empty productoEditar and not empty productoEditar.imagen}">
                                <img src="${pageContext.request.contextPath}/${productoEditar.imagen}"
                                     alt="Vista previa de ${productoEditar.nombre}">
                            </c:when>
                            <c:otherwise>
                                <span>Sin imagen seleccionada</span>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="campo">
                        <label for="categoriaId">Categoría</label>
                        <select id="categoriaId" name="categoriaId" required>
                            <option value="">Selecciona una categoría</option>
                            <c:forEach items="${requestScope.categorias}" var="cat">
                                <option value="${cat.id}"
                                        <c:if test="${productoEditar.categoriaId == cat.id}">selected</c:if>>
                                    <c:out value="${cat.nombre}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="campo">
                        <label for="nombre">Nombre del producto</label>
                        <input id="nombre" name="nombre" type="text" maxlength="150" required
                               value="<c:out value='${productoEditar.nombre}'/>"
                               placeholder="Ej. Delantal de cocina orangután">
                    </div>

                    <div class="campo">
                        <label for="descripcion">Descripción</label>
                        <textarea id="descripcion" name="descripcion" maxlength="1000"
                                  placeholder="Describe materiales, medidas y uso del producto..."><c:out value="${productoEditar.descripcion}"/></textarea>
                    </div>

                    <div class="fila-doble">
                        <div class="campo">
                            <label for="precio">Precio (MXN)</label>
                            <div class="prefijo">
                                <span>$</span>
                                <input id="precio" name="precio" type="number" min="1" max="999999" step="0.01" required
                                       value="${productoEditar.precio}">
                            </div>
                        </div>
                        <div class="campo">
                            <label for="stock">Stock disponible</label>
                            <input id="stock" name="stock" type="number" min="0" max="99999" required
                                   value="${not empty productoEditar ? productoEditar.stock : 10}">
                        </div>
                    </div>

                    <div class="campo">
                        <label for="imagen">Imagen del producto (archivo)</label>
                        <input id="imagen" name="imagen" type="file" accept="image/*">
                        <p class="ayuda">Formatos admitidos: PNG, JPG, WEBP o GIF (máx. 5 MB).</p>
                    </div>

                    <div class="form-acciones">
                        <button class="btn btn-primary" type="submit">
                            <c:choose>
                                <c:when test="${not empty productoEditar}">Actualizar producto</c:when>
                                <c:otherwise>Guardar producto</c:otherwise>
                            </c:choose>
                        </button>
                        <a class="btn btn-soft" href="${pageContext.request.contextPath}/admin/products">Limpiar</a>
                    </div>
                </form>
            </div>
        </section>

        <section class="panel" aria-labelledby="lista-titulo">
            <div class="panel-cabecera">
                <h2 id="lista-titulo">Productos publicados (<c:out value="${productos.size()}"/>)</h2>
            </div>
            <div class="tabla-scroll">
                <table class="tabla">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Imagen</th>
                            <th>Producto</th>
                            <th>Categoría</th>
                            <th>Precio</th>
                            <th>Stock</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${requestScope.productos}" var="p">
                            <tr class="${productoEditar.id == p.id ? 'editando' : ''}">
                                <td class="col-id">${p.id}</td>
                                <td>
                                    <div class="miniatura">
                                        <c:set var="imgSrc" value="${empty p.imagen ? 'assets/img/delantal-orangutan.webp' : p.imagen}"/>
                                        <img src="${pageContext.request.contextPath}/${imgSrc}" alt="<c:out value='${p.nombre}'/>">
                                    </div>
                                </td>
                                <td>
                                    <div class="t-titulo"><c:out value="${p.nombre}"/></div>
                                    <div class="t-detalle"><c:out value="${p.descripcion}"/></div>
                                </td>
                                <td><c:out value="${p.categoria}"/></td>
                                <td class="t-precio">
                                    $<fmt:formatNumber value="${p.precio}" minFractionDigits="2" maxFractionDigits="2"/>
                                </td>
                                <td>${p.stock}</td>
                                <td>
                                    <div class="acciones">
                                        <a class="btn btn-soft btn-sm"
                                           href="${pageContext.request.contextPath}/admin/products?editId=${p.id}">Editar</a>
                                        <form action="${pageContext.request.contextPath}/admin/products" method="post">
                                            <input type="hidden" name="accion" value="delete">
                                            <input type="hidden" name="id" value="${p.id}">
                                            <button class="btn btn-danger-soft btn-sm" type="submit">Eliminar</button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty requestScope.productos}">
                            <tr>
                                <td colspan="7">No hay productos registrados todavía.</td>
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
