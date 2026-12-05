package filter;

import com.google.gson.JsonObject;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import util.JwtUtil;

/**
 * Filtro JWT para endpoints protegidos de la API REST (/api/*).
 */
public class JwtFilter implements Filter {

    public static final String ATTR_CLAIMS = "jwtClaims";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String method = req.getMethod();
        if ("OPTIONS".equalsIgnoreCase(method)) {
            chain.doFilter(request, response);
            return;
        }

        String path = req.getRequestURI().substring(req.getContextPath().length() + "/api".length());
        if (path.isEmpty()) {
            path = "/";
        }

        if (requiresJwt(method, path)) {
            JsonObject claims = JwtUtil.validate(req.getHeader("Authorization"));
            if (claims == null) {
                res.setCharacterEncoding("UTF-8");
                res.setContentType("application/json");
                res.setHeader("Access-Control-Allow-Origin", "*");
                res.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type");
                res.setHeader("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
                res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                res.getWriter().write("{\"error\":\"Token requerido o inválido\"}");
                return;
            }
            req.setAttribute(ATTR_CLAIMS, claims);
        }

        chain.doFilter(request, response);
    }

    private boolean requiresJwt(String method, String path) {
        if ("POST".equalsIgnoreCase(method)
                && ("/auth/login".equals(path) || "/auth/register".equals(path))) {
            return false;
        }
        if ("GET".equalsIgnoreCase(method)
                && ("/products".equals(path) || path.startsWith("/products/") || "/categories".equals(path))) {
            return false;
        }
        return path.equals("/orders")
                || path.startsWith("/products/") && ("PUT".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method));
    }
}
