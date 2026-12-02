/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;


import config.Conexion;
import model.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
    public List<Producto> findAll(String search) throws SQLException {
        return findAll(search, null);
    }

    public List<Producto> findAll(String search, Integer categoryId) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT p.*, c.nombre categoria FROM productos p JOIN categorias c ON c.id=p.categoria_id");
        boolean hasSearch = search != null && !search.isBlank();
        if (hasSearch || categoryId != null) sql.append(" WHERE ");
        if (hasSearch) sql.append("(p.nombre LIKE ? OR p.descripcion LIKE ?)");
        if (categoryId != null) {
            if (hasSearch) sql.append(" AND ");
            sql.append("p.categoria_id=?");
        }
        sql.append(" ORDER BY p.id DESC");
        try (Connection c = Conexion.getConexion();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            int parameter = 1;
            if (hasSearch) {
                ps.setString(parameter++, "%" + search + "%");
                ps.setString(parameter++, "%" + search + "%");
            }
            if (categoryId != null) ps.setInt(parameter, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Producto> result = new ArrayList<>();
                while (rs.next()) result.add(map(rs));
                return result;
            }
        }
    }

    public Producto findById(int id) throws SQLException {
        String sql = "SELECT p.*, c.nombre categoria FROM productos p JOIN categorias c ON c.id=p.categoria_id WHERE p.id=?";
        try (Connection c = Conexion.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int create(Producto p) throws SQLException {
        String sql = "INSERT INTO productos(categoria_id,nombre,descripcion,precio,stock,imagen) VALUES(?,?,?,?,?,?)";
        return save(sql, p);
    }

    public boolean update(Producto p) throws SQLException {
        String sql = "UPDATE productos SET categoria_id=?,nombre=?,descripcion=?,precio=?,stock=?,imagen=? WHERE id=?";
        try (Connection c = Conexion.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            ps.setInt(7, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = Conexion.getConexion();
             PreparedStatement ps = c.prepareStatement("DELETE FROM productos WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private int save(String sql, Producto p) throws SQLException {
        try (Connection c = Conexion.getConexion();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, p);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    private void bind(PreparedStatement ps, Producto p) throws SQLException {
        ps.setInt(1, p.getCategoriaId());
        ps.setString(2, p.getNombre());
        ps.setString(3, p.getDescripcion());
        ps.setBigDecimal(4, p.getPrecio());
        ps.setInt(5, p.getStock());
        ps.setString(6, p.getImagen());
    }

    private Producto map(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setCategoriaId(rs.getInt("categoria_id"));
        p.setCategoria(rs.getString("categoria"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecio(rs.getBigDecimal("precio"));
        p.setStock(rs.getInt("stock"));
        p.setImagen(rs.getString("imagen"));
        return p;
    }

    public List<String[]> findCategories() throws SQLException {
        List<String[]> categories = new ArrayList<>();
        try (Connection c = Conexion.getConexion();
             PreparedStatement ps = c.prepareStatement("SELECT id,nombre FROM categorias ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) categories.add(new String[]{rs.getString("id"), rs.getString("nombre")});
        }
        return categories;
    }
}

