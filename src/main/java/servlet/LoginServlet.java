package servlet;

import dao.UsuarioDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.Usuario;
import util.PasswordUtil;

/**
 * Controlador clásico de inicio de sesión mediante sesión HTTP.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.getRequestDispatcher("/login.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            req.setAttribute("error", "Ingresa tu correo y contraseña");
            req.getRequestDispatcher("/login.jsp").forward(req, res);
            return;
        }
        try {
            Usuario u = new UsuarioDAO().findByEmailAndPassword(
                    email.trim(), PasswordUtil.md5(password));
            if (u == null) {
                req.setAttribute("error", "Correo o contraseña incorrectos");
                req.getRequestDispatcher("/login.jsp").forward(req, res);
                return;
            }
            HttpSession session = req.getSession(true);
            session.setAttribute("usuario", u);
            session.setAttribute("rol", u.getRol());
            res.sendRedirect(req.getContextPath()
                    + ("admin".equals(u.getRol()) ? "/admin/products" : "/index.html"));
        } catch (Exception e) {
            throw new ServletException("Error al iniciar sesión", e);
        }
    }
}
