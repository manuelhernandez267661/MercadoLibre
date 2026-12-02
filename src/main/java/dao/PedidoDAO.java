/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;


import config.Conexion;
import model.Pedido;
import model.PedidoItem;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PedidoDAO {
    public int create(int usuarioId, Pedido pedido) throws SQLException {
        if (pedido.getItems().isEmpty()) throw new SQLException("El pedido debe tener productos");
        for (PedidoItem item : pedido.getItems()) {
            if (item.getCantidad() < 1) throw new SQLException("La cantidad debe ser mayor a cero");
        }
        Connection c = Conexion.getConexion();
        try {
            c.setAutoCommit(false);
            BigDecimal total = BigDecimal.ZERO;
            int pedidoId;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO pedidos(usuario_id,estado,total) VALUES(?, 'pendiente', 0)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, usuarioId);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("No se generó el pedido");
                    pedidoId = keys.getInt(1);
                }
            }
            for (PedidoItem item : pedido.getItems()) {
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT precio,stock,nombre FROM productos WHERE id=? FOR UPDATE")) {
                    ps.setInt(1, item.getProductoId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Producto no encontrado");
                        BigDecimal price = rs.getBigDecimal("precio");
                        int stock = rs.getInt("stock");
                        if (stock < item.getCantidad()) throw new SQLException("Stock insuficiente");
                        item.setPrecio(price);
                        item.setProductoNombre(rs.getString("nombre"));
                        total = total.add(price.multiply(BigDecimal.valueOf(item.getCantidad())));
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO pedido_items(pedido_id,producto_id,cantidad,precio_unitario) VALUES(?,?,?,?)")) {
                    ps.setInt(1, pedidoId);
                    ps.setInt(2, item.getProductoId());
                    ps.setInt(3, item.getCantidad());
                    ps.setBigDecimal(4, item.getPrecio());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE productos SET stock=stock-? WHERE id=?")) {
                    ps.setInt(1, item.getCantidad());
                    ps.setInt(2, item.getProductoId());
                    ps.executeUpdate();
                }
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE pedidos SET total=? WHERE id=?")) {
                ps.setBigDecimal(1, total);
                ps.setInt(2, pedidoId);
                ps.executeUpdate();
            }
            c.commit();
            return pedidoId;
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.close();
        }
    }

    public List<Pedido> findAll() throws SQLException {
        String sql = "SELECT p.id,p.usuario_id,p.estado,p.total,p.fecha_creacion,u.nombre cliente," +
                "i.producto_id,i.cantidad,i.precio_unitario,pr.nombre producto " +
                "FROM pedidos p JOIN usuarios u ON u.id=p.usuario_id " +
                "LEFT JOIN pedido_items i ON i.pedido_id=p.id " +
                "LEFT JOIN productos pr ON pr.id=i.producto_id ORDER BY p.fecha_creacion DESC,p.id DESC";
        Map<Integer, Pedido> orders = new LinkedHashMap<>();
        try (Connection c = Conexion.getConexion();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                Pedido order = orders.get(id);
                if (order == null) {
                    order = new Pedido();
                    order.setId(id);
                    order.setUsuarioId(rs.getInt("usuario_id"));
                    order.setEstado(rs.getString("estado"));
                    order.setTotal(rs.getBigDecimal("total"));
                    order.setClienteNombre(rs.getString("cliente"));
                    order.setFechaCreacion(rs.getTimestamp("fecha_creacion"));
                    orders.put(id, order);
                }
                int productId = rs.getInt("producto_id");
                if (!rs.wasNull()) {
                    PedidoItem item = new PedidoItem();
                    item.setProductoId(productId);
                    item.setProductoNombre(rs.getString("producto"));
                    item.setCantidad(rs.getInt("cantidad"));
                    item.setPrecio(rs.getBigDecimal("precio_unitario"));
                    order.getItems().add(item);
                }
            }
        }
        return new ArrayList<>(orders.values());
    }
}

