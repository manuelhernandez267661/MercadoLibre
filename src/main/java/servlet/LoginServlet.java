/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servlet;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import dao.UsuarioDAO;
import model.Usuario;
import util.PasswordUtil;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            Usuario u = new UsuarioDAO().findByEmailAndPassword(
                    req.getParameter("email"), PasswordUtil.md5(req.getParameter("password")));
            if (u == null) {
                req.setAttribute("error", "Correo o contraseña incorrectos");
                req.getRequestDispatcher("/login.jsp").forward(req, res);
                return;
            }
            HttpSession session = req.getSession();
            session.setAttribute("usuario", u);
            session.setAttribute("rol", u.getRol());
            res.sendRedirect(req.getContextPath() + (u.getRol().equals("admin") ? "/admin/products" : "/index.html"));
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}

