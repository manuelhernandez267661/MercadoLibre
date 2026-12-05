package servlet;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import dao.PedidoDAO;
import dao.ProductoDAO;
import dao.UsuarioDAO;
import filter.JwtFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.stream.Collectors;
import model.Pedido;
import model.PedidoItem;
import model.Producto;
import model.Usuario;
import util.JwtUtil;
import util.PasswordUtil;

/**
 * API REST JSON para el portal público desacoplado.
 */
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
                        error(res, HttpServletResponse.SC_BAD_REQUEST, "Categoría inválida");
                        return;
                    }
                }
                json(res, HttpServletResponse.SC_OK,
                        productos.findAll(req.getParameter("search"), categoryId));
            } else if (path.startsWith("/products/")) {
                Producto p = productos.findById(id(path));
                if (p == null) {
                    error(res, HttpServletResponse.SC_NOT_FOUND, "Producto no encontrado");
                } else {
                    json(res, HttpServletResponse.SC_OK, p);
                }
            } else if (path.equals("/categories")) {
                json(res, HttpServletResponse.SC_OK, productos.findCategories().stream()
                        .map(row -> new String[]{row[0], row[1]}).toArray(String[][]::new));
            } else if (path.equals("/orders")) {
                JsonObject claims = authorized(req, res);
                if (claims == null) {
                    return;
                }
                String role = claims.get("role").getAsString();
                if ("admin".equals(role)) {
                    json(res, HttpServletResponse.SC_OK, pedidos.findAll());
                } else {
                    json(res, HttpServletResponse.SC_OK,
                            pedidos.findByUsuarioId(claims.get("sub").getAsInt()));
                }
            } else {
                error(res, HttpServletResponse.SC_NOT_FOUND, "Ruta no encontrada");
            }
        } catch (NumberFormatException e) {
            error(res, HttpServletResponse.SC_BAD_REQUEST, "Identificador inválido");
        } catch (Exception e) {
            log("Error en API GET " + path, e);
            error(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error interno del servidor");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = path(req);
        try {
            if (path.equals("/auth/login")) {
                handleLogin(req, res);
            } else if (path.equals("/auth/register")) {
                handleRegister(req, res);
            } else if (path.equals("/orders")) {
                handleCreateOrder(req, res);
            } else {
                error(res, HttpServletResponse.SC_NOT_FOUND, "Ruta no encontrada");
            }
        } catch (SQLException e) {
            error(res, HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage() != null ? e.getMessage() : "No se pudo completar la operación");
        } catch (JsonParseException | IllegalStateException | NumberFormatException | NullPointerException e) {
            error(res, HttpServletResponse.SC_BAD_REQUEST, "Datos de solicitud inválidos");
        } catch (Exception e) {
            log("Error en API POST " + path, e);
            error(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error interno del servidor");
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse res)
            throws IOException, SQLException {
        JsonObject body = readJson(req);
        String email = requiredString(body, "email");
        String password = requiredString(body, "password");
        if (email == null || password == null) {
            error(res, HttpServletResponse.SC_BAD_REQUEST, "Correo y contraseña requeridos");
            return;
        }
        Usuario u = usuarios.findByEmailAndPassword(email, PasswordUtil.md5(password));
        if (u == null) {
            error(res, HttpServletResponse.SC_UNAUTHORIZED, "Credenciales incorrectas");
            return;
        }
        HttpSession session = req.getSession(true);
        session.setAttribute("usuario", u);
        session.setAttribute("rol", u.getRol());
        JsonObject reply = new JsonObject();
        reply.addProperty("token", JwtUtil.create(u.getId(), u.getEmail(), u.getRol()));
        reply.addProperty("nombre", u.getNombre());
        reply.addProperty("email", u.getEmail());
        reply.addProperty("rol", u.getRol());
        json(res, HttpServletResponse.SC_OK, reply);
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse res)
            throws IOException, SQLException {
        JsonObject body = readJson(req);
        String nombre = requiredString(body, "nombre");
        String email = requiredString(body, "email");
        String password = requiredString(body, "password");
        if (nombre == null || email == null || password == null || password.length() < 6) {
            error(res, HttpServletResponse.SC_BAD_REQUEST,
                    "Nombre, correo y contraseña (mínimo 6 caracteres) son obligatorios");
            return;
        }
        if (usuarios.existsByEmail(email)) {
            error(res, HttpServletResponse.SC_BAD_REQUEST, "El correo ya está registrado");
            return;
        }
        Usuario u = usuarios.create(nombre, email, PasswordUtil.md5(password));
        JsonObject reply = new JsonObject();
        reply.addProperty("id", u.getId());
        reply.addProperty("nombre", u.getNombre());
        reply.addProperty("email", u.getEmail());
        reply.addProperty("rol", u.getRol());
        reply.addProperty("token", JwtUtil.create(u.getId(), u.getEmail(), u.getRol()));
        json(res, HttpServletResponse.SC_CREATED, reply);
    }

    private void handleCreateOrder(HttpServletRequest req, HttpServletResponse res)
            throws IOException, SQLException {
        JsonObject claims = authorized(req, res);
        if (claims == null) {
            return;
        }
        if (!"cliente".equals(claims.get("role").getAsString())) {
            error(res, HttpServletResponse.SC_FORBIDDEN, "Solo una cuenta de cliente puede comprar");
            return;
        }
        JsonObject body = readJson(req);
        if (!body.has("items") || !body.get("items").isJsonArray()
                || body.getAsJsonArray("items").isEmpty()) {
            error(res, HttpServletResponse.SC_BAD_REQUEST, "Agrega al menos un producto al pedido");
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
                error(res, HttpServletResponse.SC_BAD_REQUEST, "Producto o cantidad inválidos");
                return;
            }
            pedido.getItems().add(pi);
        }
        int id = pedidos.create(pedido.getUsuarioId(), pedido);
        JsonObject reply = new JsonObject();
        reply.addProperty("id", id);
        reply.addProperty("estado", "pendiente");
        json(res, HttpServletResponse.SC_CREATED, reply);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!isAdmin(req, res)) {
            return;
        }
        try {
            String path = path(req);
            if (!path.startsWith("/products/")) {
                error(res, HttpServletResponse.SC_NOT_FOUND, "Ruta no encontrada");
                return;
            }
            Producto p = productFromJson(readJson(req));
            p.setId(id(path));
            if (productos.update(p)) {
                json(res, HttpServletResponse.SC_OK, p);
            } else {
                error(res, HttpServletResponse.SC_NOT_FOUND, "Producto no encontrado");
            }
        } catch (Exception e) {
            error(res, HttpServletResponse.SC_BAD_REQUEST, "Datos de producto inválidos");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!isAdmin(req, res)) {
            return;
        }
        String path = path(req);
        try {
            if (!path.startsWith("/products/")) {
                error(res, HttpServletResponse.SC_NOT_FOUND, "Ruta no encontrada");
            } else if (productos.delete(id(path))) {
                json(res, HttpServletResponse.SC_OK, new JsonObject());
            } else {
                error(res, HttpServletResponse.SC_NOT_FOUND, "Producto no encontrado");
            }
        } catch (Exception e) {
            error(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error interno del servidor");
        }
    }

    private JsonObject authorized(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Object attr = req.getAttribute(JwtFilter.ATTR_CLAIMS);
        if (attr instanceof JsonObject claims) {
            return claims;
        }
        JsonObject claims = JwtUtil.validate(req.getHeader("Authorization"));
        if (claims == null) {
            error(res, HttpServletResponse.SC_UNAUTHORIZED, "Token requerido");
        }
        return claims;
    }

    private boolean isAdmin(HttpServletRequest req, HttpServletResponse res) throws IOException {
        JsonObject claims = authorized(req, res);
        if (claims == null) {
            return false;
        }
        if (!"admin".equals(claims.get("role").getAsString())) {
            error(res, HttpServletResponse.SC_FORBIDDEN, "Acceso de administrador requerido");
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

    private String requiredString(JsonObject body, String field) {
        if (!body.has(field) || body.get(field).isJsonNull()) {
            return null;
        }
        String val = body.get(field).getAsString().trim();
        return val.isEmpty() ? null : val;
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
