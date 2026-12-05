package servlet;

import dao.CategoriaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import model.Categoria;

/**
 * Controlador CRUD para la gestión de categorías en el panel clásico.
 */
@WebServlet("/admin/categories")
public class AdminCategoryServlet extends HttpServlet {

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            String editId = req.getParameter("editId");
            if (editId != null && !editId.isBlank()) {
                req.setAttribute("categoriaEditar", categoriaDAO.findById(Integer.parseInt(editId)));
            }
            req.setAttribute("categorias", categoriaDAO.findAll());
            req.getRequestDispatcher("/admin/categories.jsp").forward(req, res);
        } catch (Exception e) {
            throw new ServletException("No se pudieron cargar las categorías", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accion = req.getParameter("accion");
        try {
            if ("delete".equals(accion)) {
                int id = Integer.parseInt(req.getParameter("id"));
                boolean deleted = categoriaDAO.delete(id);
                req.getSession().setAttribute(deleted ? "mensaje" : "error",
                        deleted ? "Categoría eliminada correctamente" : "No se encontró la categoría");
            } else {
                String nombre = req.getParameter("nombre");
                if (nombre == null || nombre.isBlank()) {
                    req.getSession().setAttribute("error", "El nombre de la categoría es obligatorio");
                    res.sendRedirect(req.getContextPath() + "/admin/categories");
                    return;
                }
                Categoria c = new Categoria();
                c.setNombre(nombre.trim());
                if ("update".equals(accion) && req.getParameter("id") != null && !req.getParameter("id").isBlank()) {
                    c.setId(Integer.parseInt(req.getParameter("id")));
                    boolean updated = categoriaDAO.update(c);
                    req.getSession().setAttribute(updated ? "mensaje" : "error",
                            updated ? "Categoría actualizada correctamente" : "No se encontró la categoría");
                } else {
                    categoriaDAO.create(c);
                    req.getSession().setAttribute("mensaje", "Categoría creada correctamente");
                }
            }
        } catch (Exception e) {
            log("No se pudo completar la operación de categoría", e);
            req.getSession().setAttribute("error",
                    "No se pudo guardar o eliminar la categoría. Verifica que no esté asociada a productos.");
        }
        res.sendRedirect(req.getContextPath() + "/admin/categories");
    }
}
