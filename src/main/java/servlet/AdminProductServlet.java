/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servlet;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import dao.ProductoDAO;
import model.Producto;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;

@WebServlet("/admin/products")
@MultipartConfig
public class AdminProductServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            ProductoDAO dao = new ProductoDAO();
            req.setAttribute("productos", dao.findAll(null));
            req.setAttribute("categorias", dao.findCategories());
            req.getRequestDispatcher("/admin/products.jsp").forward(req, res);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            if ("delete".equals(req.getParameter("accion")) && req.getParameter("id") != null) {
                boolean deleted = new ProductoDAO().delete(Integer.parseInt(req.getParameter("id")));
                req.getSession().setAttribute(deleted ? "mensaje" : "error",
                        deleted ? "Producto eliminado" : "No se encontró el producto");
                res.sendRedirect(req.getContextPath() + "/admin/products");
                return;
            }
            Producto p = new Producto();
            p.setCategoriaId(Integer.parseInt(req.getParameter("categoriaId")));
            p.setNombre(req.getParameter("nombre"));
            p.setDescripcion(req.getParameter("descripcion"));
            p.setPrecio(new BigDecimal(req.getParameter("precio")));
            p.setStock(Integer.parseInt(req.getParameter("stock")));
            if ("update".equals(req.getParameter("accion")) && req.getParameter("id") != null) {
                p.setId(Integer.parseInt(req.getParameter("id")));
                p.setImagen(req.getParameter("imagenActual"));
                Part image = req.getPart("imagen");
                if (image != null && image.getSize() > 0) p.setImagen(saveImage(image));
                if (!new ProductoDAO().update(p)) {
                    req.getSession().setAttribute("error", "No se encontró el producto");
                    res.sendRedirect(req.getContextPath() + "/admin/products");
                    return;
                }
                req.getSession().setAttribute("mensaje", "Producto actualizado");
                res.sendRedirect(req.getContextPath() + "/admin/products");
                return;
            }

            String imageName = null;
            Part image = req.getPart("imagen");
            if (image != null && image.getSize() > 0) {
                imageName = saveImage(image).substring("uploads/".length());
            }
            p.setImagen(imageName == null ? "" : "uploads/" + imageName);
            new ProductoDAO().create(p);
            req.getSession().setAttribute("mensaje", "Producto creado correctamente");
            res.sendRedirect(req.getContextPath() + "/admin/products");
        } catch (Exception e) {
            log("No se pudo guardar el producto", e);
            req.getSession().setAttribute("error", "No se pudo guardar el producto. Revisa los datos e inténtalo de nuevo.");
            res.sendRedirect(req.getContextPath() + "/admin/products");
        }
    }

    private String saveImage(Part image) throws IOException {
        String submittedName = Paths.get(image.getSubmittedFileName()).getFileName().toString();
        String imageName = System.currentTimeMillis() + "_" + submittedName;
        Path uploadDir = Paths.get(getServletContext().getRealPath("/uploads"));
        Files.createDirectories(uploadDir);
        image.write(uploadDir.resolve(imageName).toString());
        return "uploads/" + imageName;
    }
}

