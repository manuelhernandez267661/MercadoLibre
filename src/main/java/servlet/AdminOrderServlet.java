package servlet;

import dao.PedidoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

/**
 * Controlador de pedidos del panel de administración clásico.
 */
@WebServlet("/admin/orders")
public class AdminOrderServlet extends HttpServlet {

    private static final Set<String> ESTADOS_VALIDOS = Set.of("pendiente", "enviado", "entregado", "cancelado");
    private final PedidoDAO pedidoDAO = new PedidoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            req.setAttribute("pedidos", pedidoDAO.findAll());
            req.getRequestDispatcher("/admin/orders.jsp").forward(req, res);
        } catch (Exception e) {
            throw new ServletException("No se pudieron cargar los pedidos", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            String estado = req.getParameter("estado");
            if (estado == null || !ESTADOS_VALIDOS.contains(estado)) {
                req.getSession().setAttribute("error", "Estado de pedido inválido");
            } else if (pedidoDAO.updateStatus(id, estado)) {
                req.getSession().setAttribute("mensaje", "Estado del pedido #" + id + " actualizado a " + estado);
            } else {
                req.getSession().setAttribute("error", "No se encontró el pedido #" + id);
            }
        } catch (Exception e) {
            log("Error al actualizar el estado del pedido", e);
            req.getSession().setAttribute("error", "No se pudo actualizar el estado del pedido");
        }
        res.sendRedirect(req.getContextPath() + "/admin/orders");
    }
}
