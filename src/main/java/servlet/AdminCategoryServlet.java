/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servlet;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import config.Conexion;
import java.io.IOException;
import java.sql.*;

@WebServlet("/admin/categories")
public class AdminCategoryServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try (Connection c = Conexion.getConexion();
             PreparedStatement ps = c.prepareStatement("SELECT id,nombre FROM categorias ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            java.util.List<String[]> categorias = new java.util.ArrayList<>();
            while (rs.next()) categorias.add(new String[]{rs.getString("id"), rs.getString("nombre")});
            req.setAttribute("categorias", categorias);
            req.getRequestDispatcher("/admin/categories.jsp").forward(req, res);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            if ("delete".equals(req.getParameter("accion"))) {
                try (Connection c = Conexion.getConexion();
                     PreparedStatement ps = c.prepareStatement("DELETE FROM categorias WHERE id=?")) {
                    ps.setInt(1, Integer.parseInt(req.getParameter("id")));
                    int deleted = ps.executeUpdate();
                    req.getSession().setAttribute(deleted > 0 ? "mensaje" : "error",
                            deleted > 0 ? "Categoría eliminada" : "No se encontró la categoría");
                }
            } else {
                String nombre = req.getParameter("nombre");
                if ("update".equals(req.getParameter("accion"))) {
                    try (Connection c = Conexion.getConexion();
                         PreparedStatement ps = c.prepareStatement("UPDATE categorias SET nombre=? WHERE id=?")) {
                        ps.setString(1, nombre);
                        ps.setInt(2, Integer.parseInt(req.getParameter("id")));
                        ps.executeUpdate();
                    }
                } else {
                    try (Connection c = Conexion.getConexion();
                         PreparedStatement ps = c.prepareStatement("INSERT INTO categorias(nombre) VALUES (?)")) {
                        ps.setString(1, nombre);
                        ps.executeUpdate();
                    }
                }
            }
            if (!"delete".equals(req.getParameter("accion"))) {
                req.getSession().setAttribute("mensaje", "Operación realizada correctamente");
            }
            res.sendRedirect(req.getContextPath() + "/admin/categories");
        } catch (Exception e) {
            log("No se pudo completar la operación de categoría", e);
            req.getSession().setAttribute("error", "No se pudo guardar o eliminar. Revisa si la categoría está en uso.");
            res.sendRedirect(req.getContextPath() + "/admin/categories");
        }
    }
}

