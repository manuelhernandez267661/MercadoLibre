/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servlet;


import com.google.gson.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import dao.*;
import model.*;
import util.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.stream.Collectors;

@WebServlet("/api/*")
public class ApiServlet extends HttpServlet {
    private final Gson gson = new GsonBuilder().serializeNulls().create();
    private final ProductoDAO productos = new ProductoDAO();
    private final UsuarioDAO usuarios = new UsuarioDAO();
    private final PedidoDAO pedidos = new PedidoDAO();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        res.setCharacterEncoding("UTF-8");
        res.setContentType("application/json");
        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type");
        res.setHeader("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            res.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;
        }
        super.service(req, res);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = path(req);
        try {
            if (path.equals("/products")) {
                Integer categoryId = null;
                String categoryParameter = req.getParameter("categoryId");
                if (categoryParameter != null && !categoryParameter.isBlank()) {
                    categoryId = Integer.valueOf(categoryParameter);
                    if (categoryId < 1) {
                        error(res, 400, "Categoría inválida");
                        return;
                    }
                }
                json(res, HttpServletResponse.SC_OK,
                        productos.findAll(req.getParameter("search"), categoryId));
            } else if (path.startsWith("/products/")) {
                Producto p = productos.findById(id(path));
                if (p == null) error(res, 404, "Producto no encontrado");
                else json(res, 200, p);
            } else if (path.equals("/categories")) {
                json(res, 200, productos.findCategories().stream()
                        .map(row -> new String[]{row[0], row[1]}).toArray(String[][]::new));
            } else {
                error(res, 404, "Ruta no encontrada");
            }
        } catch (Exception e) {
            if (e instanceof NumberFormatException) error(res, 400, "Identificador inválido");
            else error(res, 500, "Error interno del servidor");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = path(req);
        try {
            if (path.equals("/auth/login")) {
                JsonObject body = readJson(req);
                Usuario u = usuarios.findByEmailAndPassword(
                        body.get("email").getAsString(),
                        PasswordUtil.md5(body.get("password").getAsString()));
                if (u == null) {
                    error(res, 401, "Credenciales incorrectas");
                } else {
                    HttpSession session = req.getSession(true);
                    session.setAttribute("usuario", u);
                    session.setAttribute("rol", u.getRol());
                    JsonObject reply = new JsonObject();
                    reply.addProperty("token", JwtUtil.create(u.getId(), u.getEmail(), u.getRol()));
                    reply.addProperty("nombre", u.getNombre());
                    reply.addProperty("rol", u.getRol());
                    json(res, 200, reply);
                }
            } else if (path.equals("/auth/register")) {
                JsonObject body = readJson(req);
                Usuario u = usuarios.create(body.get("nombre").getAsString(),
                        body.get("email").getAsString(),
                        PasswordUtil.md5(body.get("password").getAsString()));
                json(res, 201, u);
            } else if (path.equals("/orders")) {
                JsonObject claims = authorized(req, res);
                if (claims == null) return;
                if (!"cliente".equals(claims.get("role").getAsString())) {
                    error(res, 403, "Solo una cuenta de cliente puede comprar");
                    return;
                }
                JsonObject body = readJson(req);
                if (!body.has("items") || !body.get("items").isJsonArray()
                        || body.getAsJsonArray("items").isEmpty()) {
                    error(res, 400, "Agrega al menos un producto al pedido");
                    return;
                }
                Pedido pedido = new Pedido();
                pedido.setUsuarioId(claims.get("sub").getAsInt());
                for (JsonElement item : body.getAsJsonArray("items")) {
                    JsonObject row = item.getAsJsonObject();
                    PedidoItem pi = new PedidoItem();
                    pi.setProductoId(row.get("productoId").getAsInt());
                    pi.setCantidad(row.get("cantidad").getAsInt());
                    if (pi.getProductoId() < 1 || pi.getCantidad() < 1) {
                        error(res, 400, "Producto o cantidad inválidos");
                        return;
                    }
                    pedido.getItems().add(pi);
                }
                int id = pedidos.create(pedido.getUsuarioId(), pedido);
                JsonObject reply = new JsonObject();
                reply.addProperty("id", id);
                reply.addProperty("estado", "pendiente");
                json(res, 201, reply);
            } else {
                error(res, 404, "Ruta no encontrada");
            }
        } catch (SQLException e) {
            error(res, 400, "No se pudo completar la operación en la base de datos");
        } catch (JsonParseException | IllegalStateException | NumberFormatException e) {
            error(res, 400, "Datos de solicitud inválidos");
        } catch (Exception e) {
            log("Error en API POST " + path, e);
            error(res, 500, "Error interno del servidor");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!isAdmin(req, res)) return;
        try {
            String path = path(req);
            if (!path.startsWith("/products/")) {
                error(res, 404, "Ruta no encontrada");
                return;
            }
            Producto p = productFromJson(readJson(req));
            p.setId(id(path));
            if (productos.update(p)) {
                json(res, 200, p);
            } else {
                error(res, 404, "Producto no encontrado");
            }
        } catch (Exception e) {
            error(res, 400, "Datos de producto inválidos");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!isAdmin(req, res)) return;
        String path = path(req);
        try {
            if (!path.startsWith("/products/")) {
                error(res, 404, "Ruta no encontrada");
            } else if (productos.delete(id(path))) {
                json(res, 200, new JsonObject());
            } else {
                error(res, 404, "Producto no encontrado");
            }
        } catch (Exception e) {
            error(res, 500, "Error interno del servidor");
        }
    }

    private JsonObject authorized(HttpServletRequest req, HttpServletResponse res) throws IOException {
        JsonObject claims = JwtUtil.validate(req.getHeader("Authorization"));
        if (claims == null) {
            error(res, 401, "Token requerido");
        }
        return claims;
    }

    private boolean isAdmin(HttpServletRequest req, HttpServletResponse res) throws IOException {
        JsonObject claims = authorized(req, res);
        if (claims == null) return false;
        if (!"admin".equals(claims.get("role").getAsString())) {
            error(res, 403, "Acceso de administrador requerido");
            return false;
        }
        return true;
    }

    private Producto productFromJson(JsonObject body) {
        Producto p = new Producto();
        p.setCategoriaId(body.get("categoriaId").getAsInt());
        p.setNombre(body.get("nombre").getAsString());
        p.setDescripcion(body.has("descripcion") ? body.get("descripcion").getAsString() : "");
        p.setPrecio(new BigDecimal(body.get("precio").getAsString()));
        p.setStock(body.get("stock").getAsInt());
        p.setImagen(body.has("imagen") ? body.get("imagen").getAsString() : "");
        return p;
    }

    private JsonObject readJson(HttpServletRequest req) throws IOException {
        String text = req.getReader().lines().collect(Collectors.joining());
        return JsonParser.parseString(text).getAsJsonObject();
    }

    private String path(HttpServletRequest req) {
        String path = req.getRequestURI().substring(req.getContextPath().length() + "/api".length());
        return path.isEmpty() ? "/" : path;
    }

    private int id(String path) {
        return Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
    }

    private void json(HttpServletResponse res, int status, Object value) throws IOException {
        res.setStatus(status);
        res.getWriter().write(gson.toJson(value));
    }

    private void error(HttpServletResponse res, int status, String message) throws IOException {
        JsonObject error = new JsonObject();
        error.addProperty("error", message);
        json(res, status, error);
    }
}

