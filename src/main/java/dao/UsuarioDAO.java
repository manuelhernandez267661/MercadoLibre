package dao;

import config.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import model.Usuario;

/**
 * Objeto de acceso a datos para usuarios y autenticación.
 */
public class UsuarioDAO {

    public Usuario findByEmailAndPassword(String email, String passwordMd5) throws SQLException {
        String sql = "SELECT id, nombre, email, rol FROM usuarios WHERE email = ? AND password_md5 = ?";
        try (Connection c = Conexion.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, passwordMd5);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public boolean existsByEmail(String email) throws SQLException {
        String sql = "SELECT 1 FROM usuarios WHERE email = ?";
        try (Connection c = Conexion.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Usuario create(String nombre, String email, String passwordMd5) throws SQLException {
        String sql = "INSERT INTO usuarios(nombre, email, password_md5, rol) VALUES(?, ?, ?, 'cliente')";
        try (Connection c = Conexion.getConexion();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            ps.setString(2, email);
            ps.setString(3, passwordMd5);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                Usuario u = new Usuario();
                u.setNombre(nombre);
                u.setEmail(email);
                u.setRol("cliente");
                if (keys.next()) {
                    u.setId(keys.getInt(1));
                }
                return u;
            }
        }
    }

    private Usuario map(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNombre(rs.getString("nombre"));
        u.setEmail(rs.getString("email"));
        u.setRol(rs.getString("rol"));
        return u;
    }
}
