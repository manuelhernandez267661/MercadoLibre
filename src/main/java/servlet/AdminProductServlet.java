package servlet;

import dao.CategoriaDAO;
import dao.ProductoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import model.Producto;

/**
 * Controlador CRUD para la administración clásica de productos y carga de imágenes.
 */
@WebServlet("/admin/products")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class AdminProductServlet extends HttpServlet {

    private static final String DEFAULT_IMAGE = "assets/img/delantal-orangutan.webp";
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".png", ".jpg", ".jpeg", ".webp", ".gif");

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            String editId = req.getParameter("editId");
            if (editId != null && !editId.isBlank()) {
                req.setAttribute("productoEditar", productoDAO.findById(Integer.parseInt(editId)));
            }
            req.setAttribute("productos", productoDAO.findAll(null));
            req.setAttribute("categorias", categoriaDAO.findAll());
            req.getRequestDispatcher("/admin/products.jsp").forward(req, res);
        } catch (Exception e) {
            throw new ServletException("No se pudieron cargar los productos", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            String accion = req.getParameter("accion");
            if ("delete".equals(accion) && req.getParameter("id") != null) {
                boolean deleted = productoDAO.delete(Integer.parseInt(req.getParameter("id")));
                req.getSession().setAttribute(deleted ? "mensaje" : "error",
                        deleted ? "Producto eliminado correctamente" : "No se encontró el producto");
                res.sendRedirect(req.getContextPath() + "/admin/products");
                return;
            }

            Producto p = parseProduct(req);
            Part image = req.getPart("imagen");

            if ("update".equals(accion) && req.getParameter("id") != null && !req.getParameter("id").isBlank()) {
                p.setId(Integer.parseInt(req.getParameter("id")));
                String currentImg = req.getParameter("imagenActual");
                p.setImagen(currentImg != null && !currentImg.isBlank() ? currentImg : DEFAULT_IMAGE);
                if (image != null && image.getSize() > 0) {
                    p.setImagen(saveImage(image));
                }
                if (!productoDAO.update(p)) {
                    req.getSession().setAttribute("error", "No se encontró el producto a actualizar");
                } else {
                    req.getSession().setAttribute("mensaje", "Producto actualizado correctamente");
                }
                res.sendRedirect(req.getContextPath() + "/admin/products");
                return;
            }

            if (image != null && image.getSize() > 0) {
                p.setImagen(saveImage(image));
            } else {
                String imagenUrl = req.getParameter("imagenUrl");
                p.setImagen(imagenUrl != null && !imagenUrl.isBlank() ? imagenUrl.trim() : DEFAULT_IMAGE);
            }
            productoDAO.create(p);
            req.getSession().setAttribute("mensaje", "Producto creado correctamente");
        } catch (IllegalArgumentException e) {
            req.getSession().setAttribute("error", e.getMessage());
        } catch (Exception e) {
            log("No se pudo guardar el producto", e);
            req.getSession().setAttribute("error",
                    "No se pudo guardar el producto. Verifica que no esté incluido en pedidos existentes o revisa los datos.");
        }
        res.sendRedirect(req.getContextPath() + "/admin/products");
    }

    private Producto parseProduct(HttpServletRequest req) {
        String nombre = req.getParameter("nombre");
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio");
        }
        BigDecimal precio = new BigDecimal(req.getParameter("precio"));
        int stock = Integer.parseInt(req.getParameter("stock"));
        if (precio.compareTo(BigDecimal.ZERO) < 0 || stock < 0) {
            throw new IllegalArgumentException("El precio y el stock deben ser mayores o iguales a cero");
        }
        Producto p = new Producto();
        p.setCategoriaId(Integer.parseInt(req.getParameter("categoriaId")));
        p.setNombre(nombre.trim());
        String descripcion = req.getParameter("descripcion");
        p.setDescripcion(descripcion != null ? descripcion.trim() : "");
        p.setPrecio(precio);
        p.setStock(stock);
        return p;
    }

    private String saveImage(Part image) throws IOException {
        String submittedName = Paths.get(image.getSubmittedFileName()).getFileName().toString()
                .replaceAll("[^a-zA-Z0-9._-]", "_");
        int dot = submittedName.lastIndexOf('.');
        String ext = dot >= 0 ? submittedName.substring(dot).toLowerCase() : "";
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Formato de imagen no válido. Usa PNG, JPG, WEBP o GIF.");
        }
        String imageName = System.currentTimeMillis() + "_" + submittedName;
        String realPath = getServletContext().getRealPath("/uploads");
        Path uploadDir = realPath != null
                ? Paths.get(realPath)
                : Paths.get(System.getProperty("java.io.tmpdir"), "mercadolibre-uploads");
        Files.createDirectories(uploadDir);
        image.write(uploadDir.resolve(imageName).toString());
        return "uploads/" + imageName;
    }
}
