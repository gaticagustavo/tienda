package modelo;

import Modelo.MProveedor;
import Modelo.Mventas;
import Vistas.Proveedores;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement; 
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.JOptionPane;

public class Consultas {
    private Conexion conexion;

    public Consultas() {
        this.conexion = new Conexion();
    }
   
    // --- Métodos de Producto (ajustados para cantidadStock) ---
    public List<Mproducto> listar() {
        List<Mproducto> productos = new ArrayList<>();
         String sql = "SELECT p.*, prov.nombre as nombre FROM productos p LEFT JOIN proveedores prov ON p.id_proveedor = prov.id_proveedor";
        

        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Mproducto p = new Mproducto();
                p.setId(rs.getInt("id_producto"));
                p.setNombre(rs.getString("nombre"));
                p.setPrecio(rs.getDouble("precio"));
                p.setCantidadStock(rs.getInt("cantidad"));
                p.setTipo(rs.getString("tipo"));
                p.setIdProveedor(rs.getInt("id_proveedor"));
                productos.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return productos;
    }

    public Mproducto buscarPorNombre(String nombre) {
        Mproducto producto = null;
        String sql = "SELECT id_producto, nombre, precio, cantidad,tipo FROM productos WHERE LOWER(nombre) = LOWER(?)";

        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    producto = new Mproducto();
                    producto.setId(rs.getInt("id_producto"));
                    producto.setNombre(rs.getString("nombre"));
                    producto.setPrecio(rs.getDouble("precio"));
                    producto.setCantidadStock(rs.getInt("cantidad")); // Usar setCantidadStock
                    producto.setTipo(rs.getString("tipo"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return producto;
    }

    public boolean registrar(Mproducto producto) {
        String sql = "INSERT INTO productos (nombre, precio, cantidad, tipo, id_proveedor) VALUES (?,?,?,?,?)";
        

        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

             ps.setString(1, producto.getNombre());
            ps.setDouble(2, producto.getPrecio());
            ps.setInt(3, producto.getCantidadStock());
            ps.setString(4, producto.getTipo());
            ps.setInt(5, producto.getIdProveedor());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizar(Mproducto producto) {
        String sql = "UPDATE productos SET nombre=?, precio=?, cantidad=?, tipo=?, id_proveedor=? WHERE id_producto=?";

        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

           ps.setString(1, producto.getNombre());
            ps.setDouble(2, producto.getPrecio());
            ps.setInt(3, producto.getCantidad());
            ps.setString(4, producto.getTipo());
            ps.setInt(5, producto.getIdProveedor());
            ps.setInt(6, producto.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizarStock(int idProducto, int cantidadVendida) {
    String sql = "UPDATE productos SET cantidad = cantidad - ? WHERE id_producto = ? AND cantidad >= ?";
    try (Connection con = conexion.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, cantidadVendida);
        ps.setInt(2, idProducto);
        ps.setInt(3, cantidadVendida);
        int rowsAffected = ps.executeUpdate();
        return rowsAffected > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

    // --- Métodos de Envío (ajustados para costoEnvioBase y productos) ---

    
   public boolean registrarEnvio(MEnviosD envio) {
    String sql = "INSERT INTO envios_domicilio (cliente, direccion, estado, fecha_envio, hora_envio, costo_envio, notas) VALUES (?, ?, ?, ?, ?, ?, ?)";
    try (Connection con = conexion.getConexion();
         PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
        ps.setString(1, envio.getCliente());
        ps.setString(2, envio.getDireccion());
        ps.setString(3, envio.getEstado());
        ps.setDate(4, java.sql.Date.valueOf(envio.getFechaEnvio()));
        ps.setTime(5, java.sql.Time.valueOf(envio.getHoraEnvio()));
        ps.setDouble(6, envio.getCostoEnvioBase());
        ps.setString(7, envio.getNotas());
        int affectedRows = ps.executeUpdate();
        if (affectedRows > 0) {
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    envio.setId(rs.getInt(1)); // Asignar el ID generado al objeto MEnviosD
                }
            }
            return true;
        }
        return false;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

   public boolean existeProducto(int idProducto) {
    String sql = "SELECT COUNT(*) FROM productos WHERE id_producto = ?";
    try (Connection con = conexion.getConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, idProducto);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getInt(1) > 0; // Retorna true si hay al menos un registro
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false; 
}

   public Mproducto buscarPorId(int idProducto) {
        Mproducto producto = null;
        String sql = "SELECT * FROM productos WHERE id_producto = ?";
        try (Connection con = conexion.getConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                producto = new Mproducto();
                producto.setId(rs.getInt("id_producto"));
                producto.setNombre(rs.getString("nombre"));
                producto.setPrecio(rs.getDouble("precio"));
                producto.setCantidadStock(rs.getInt("cantidad"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return producto;
    }
    public boolean actualizarProducto(Mproducto producto) {
        String sql = "UPDATE producto SET cantidad = ? WHERE id_producto = ?";
        try (Connection con = conexion.getConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, producto.getCantidadStock());
            ps.setInt(2, producto.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
   
//-------------
    public boolean registrarProductosEnvio(int idEnvio, List<Mproducto> productos) {
    String sqlInsert = "INSERT INTO envios_productos (id_envio, id_producto, cantidad_seleccionada) VALUES (?, ?, ?)";
    String sqlUpdateStock = "UPDATE productos SET cantidad = cantidad - ? WHERE id_producto = ?";

    Connection con = null;
    PreparedStatement psInsert = null;
    PreparedStatement psUpdateStock = null;
    boolean success = true;

    try {
        con = conexion.getConexion();
        con.setAutoCommit(false); // Iniciar transacción

        psInsert = con.prepareStatement(sqlInsert);
        psUpdateStock = con.prepareStatement(sqlUpdateStock); 

        for (Mproducto producto : productos) {
            psInsert.setInt(1, idEnvio); 
            psInsert.setInt(2, producto.getId());
            psInsert.setInt(3, producto.getCantidadSeleccionada()); // Establecer la cantidad seleccionada
            psInsert.addBatch();

            // Actualizar stock del producto
            psUpdateStock.setInt(1, producto.getCantidadSeleccionada()); // Establecer la cantidad a restar
            psUpdateStock.setInt(2, producto.getId()); // Establecer el id_producto
            psUpdateStock.addBatch();
        }

        int[] insertResults = psInsert.executeBatch();
        int[] updateStockResults = psUpdateStock.executeBatch();

        for (int res : insertResults) {
            if (res <= 0) success = false;
        }
        for (int res : updateStockResults) {
            if (res <= 0) success = false;
        }

        if (success) {
            con.commit(); // Confirmar transacción
        } else {
            con.rollback(); // Revertir si algo falló
        }

    } catch (SQLException e) {
        e.printStackTrace();
        success = false;
        if (con != null) {
            try {
                con.rollback(); // Revertir en caso de excepción
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    } finally {
        if (con != null) {
            try {
                con.setAutoCommit(true); // Restaurar auto-commit
                if (psInsert != null) psInsert.close();
                if (psUpdateStock != null) psUpdateStock.close(); 
                con.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
    return success;
}


  public List<Mproducto> cargarProductosDeEnvio(int idEnvio) {
    List<Mproducto> productos = new ArrayList<>();
    String sql = "SELECT p.*, ep.cantidad_seleccionada " +
                 "FROM productos p " +
                 "JOIN envios_productos ep ON p.id_producto = ep.id_producto " +
                 "WHERE ep.id_envio = ?";
    
    try (Connection con = conexion.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, idEnvio);
        
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Mproducto p = new Mproducto();
                p.setId(rs.getInt("id_producto"));
                p.setNombre(rs.getString("nombre"));
                p.setPrecio(rs.getDouble("precio"));
                p.setCantidadStock(rs.getInt("cantidad")); // Usar setCantidadStock
                p.setCantidadSeleccionada(rs.getInt("cantidad_seleccionada")); // Usar setCantidadSeleccionada
                productos.add(p);
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return productos;
}

public List<MEnviosD> listarEnvios() {
    List<MEnviosD> envios = new ArrayList<>();
    String sql = "SELECT * FROM envios_domicilio ORDER BY id DESC";
    
    try (Connection con = conexion.getConexion();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        
        while (rs.next()) {
            MEnviosD envio = new MEnviosD();
            envio.setId(rs.getInt("id"));
           // envio.setIdVenta(rs.getInt("id_ventas"));
            envio.setCliente(rs.getString("cliente"));
            envio.setDireccion(rs.getString("direccion"));
            envio.setEstado(rs.getString("estado"));
            envio.setFechaEnvio(rs.getDate("fecha_envio").toLocalDate());
            envio.setHoraEnvio(rs.getTime("hora_envio").toLocalTime());
            envio.setCostoEnvioBase(rs.getDouble("costo_envio"));
            envio.setNotas(rs.getString("notas"));
            
            // Load products for this delivery
            envio.setProductos(cargarProductosDeEnvio(envio.getId()));
            
            envios.add(envio);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return envios;
}


    public boolean actualizarEnvio(MEnviosD envio) {
       String sql = "UPDATE envios_domicilio SET cliente=?, direccion=?, estado=?, fecha_envio=?, hora_envio=?, costo_envio=?, notas=? WHERE id=?";
    
        Connection con = null;
        PreparedStatement ps = null;
        boolean success = false;

        try {
            con = conexion.getConexion();
            con.setAutoCommit(false); // Iniciar transacción

            ps = con.prepareStatement(sql);
           // ps.setInt(1, envio.getIdVenta());
           ps.setString(1, envio.getCliente());
        ps.setString(2, envio.getDireccion());
        ps.setString(3, envio.getEstado());
        ps.setDate(4, java.sql.Date.valueOf(envio.getFechaEnvio()));
        ps.setTime(5, java.sql.Time.valueOf(envio.getHoraEnvio()));
        ps.setDouble(6, envio.getCostoEnvioBase());
        ps.setString(7, envio.getNotas());
        ps.setInt(8, envio.getId());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
              
                if (!actualizarProductosEnvioExistente(envio.getId(), envio.getProductos(), con)) {
                    con.rollback(); 
                    return false;
                }
                success = true;
            }

            if (success) {
                con.commit(); // Confirmar transacción
            } else {
                con.rollback(); // Revertir si algo falló
            }

        } catch (SQLException e) {
            e.printStackTrace();
            success = false;
            if (con != null) {
                try {
                    con.rollback(); // Revertir en caso de excepción
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true); // Restaurar auto-commit
                    if (ps != null) ps.close();
                    con.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
        return success;
    }
    private boolean actualizarProductosEnvioExistente(int idEnvio, List<Mproducto> nuevosProductos, Connection con) throws SQLException {
        // 1. Obtener productos actuales del envío para devolver stock
        List<Mproducto> productosActuales = cargarProductosDeEnvio(idEnvio);

        // 2. Devolver stock de productos actuales
        String sqlDevolverStock = "UPDATE productos SET cantidad = cantidad + ? WHERE id_producto = ?";
        try (PreparedStatement psDevolver = con.prepareStatement(sqlDevolverStock)) {
            for (Mproducto p : productosActuales) {
                psDevolver.setInt(1, p.getCantidadSeleccionada());
                psDevolver.setInt(2, p.getId());
                psDevolver.addBatch();
            }
            psDevolver.executeBatch();
        }

        // 3. Eliminar registros antiguos de envios_producto
        String sqlDeleteOld = "DELETE FROM envios_productos WHERE id_envio = ?";
        try (PreparedStatement psDelete = con.prepareStatement(sqlDeleteOld)) {
            psDelete.setInt(1, idEnvio);
            psDelete.executeUpdate();
        }

        // 4. Insertar nuevos productos y restar stock
        String sqlInsertNew = "INSERT INTO envios_productos (id_envio, id_producto, cantidad_seleccionada) VALUES (?, ?, ?)";
        String sqlRestarStock = "UPDATE productos SET cantidad = cantidad - ? WHERE id_producto = ?";

        try (PreparedStatement psInsert = con.prepareStatement(sqlInsertNew);
             PreparedStatement psRestar = con.prepareStatement(sqlRestarStock)) {
            for (Mproducto producto : nuevosProductos) {
                psInsert.setInt(1, idEnvio);
                psInsert.setInt(2, producto.getId());
                psInsert.setInt(3, producto.getCantidadSeleccionada());
                psInsert.addBatch();

                psRestar.setInt(1, producto.getCantidadSeleccionada());
                psRestar.setInt(2, producto.getId());
                psRestar.addBatch();
            }
            psInsert.executeBatch();
            psRestar.executeBatch();
        }
        return true;
    }

    public boolean eliminarEnvio(int idEnvio) {
        Connection con = null;
        boolean success = false;
        try {
            con = conexion.getConexion();
            con.setAutoCommit(false); 
            // 1. Cargar productos del envío para devolver stock
            List<Mproducto> productosDelEnvio = cargarProductosDeEnvio(idEnvio);
            // 2. Devolver stock de los productos
            String sqlDevolverStock = "UPDATE productos SET cantidad = cantidad + ? WHERE id_producto = ?";
            try (PreparedStatement psDevolver = con.prepareStatement(sqlDevolverStock)) {
                for (Mproducto p : productosDelEnvio) {
                    psDevolver.setInt(1, p.getCantidadSeleccionada());
                    psDevolver.setInt(2, p.getId());
                    psDevolver.addBatch();
                }
                psDevolver.executeBatch();
            }
            // 3. Eliminar registros de envios_producto
            String sqlDeleteProductos = "DELETE FROM envios_productos WHERE id_envio = ?";
            try (PreparedStatement psDeleteProductos = con.prepareStatement(sqlDeleteProductos)) {
                psDeleteProductos.setInt(1, idEnvio);
                psDeleteProductos.executeUpdate();
            }

            // 4. Eliminar el registro de envios_domicilio
            String sqlDeleteEnvio = "DELETE FROM envios_domicilio WHERE id = ?";
            try (PreparedStatement psDeleteEnvio = con.prepareStatement(sqlDeleteEnvio)) {
                psDeleteEnvio.setInt(1, idEnvio);
                success = psDeleteEnvio.executeUpdate() > 0;
            }

            if (success) {
                con.commit(); // Confirmar transacción
            } else {
                con.rollback(); // Revertir si algo falló
            }

        } catch (SQLException e) {
            e.printStackTrace();
            success = false;
            if (con != null) {
                try {
                    con.rollback(); // Revertir en caso de excepción
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true); // Restaurar auto-commit
                    con.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
        return success;
    
}
public boolean eliminarPorNombre(String nombre) {
     String sql = "DELETE FROM productos WHERE nombre=?";
    try (Connection con = conexion.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, nombre);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, "Error de base de datos al eliminar producto: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        return false;
    }
}

//------------- PROVEEDORES

    public boolean registrarProveedor(MProveedor proveedor) {
        String sql = "INSERT INTO proveedores (nombre, contacto, telefono, email, direccion) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, proveedor.getNombre());
            ps.setString(2, proveedor.getContacto());
            ps.setString(3, proveedor.getTelefono());
            ps.setString(4, proveedor.getEmail());
            ps.setString(5, proveedor.getDireccion());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // e.printStackTrace(); 
            if (e.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(null, "El nombre del proveedor ya existe.", "Error de Registro", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "Error de base de datos al registrar proveedor: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            return false;
        }
    }

    public boolean actualizarProveedor(MProveedor proveedor) {
        String sql = "UPDATE proveedores SET nombre=?, contacto=?, telefono=?, email=?, direccion=? WHERE id_proveedor=?";
        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, proveedor.getNombre());
            ps.setString(2, proveedor.getContacto());
            ps.setString(3, proveedor.getTelefono());
            ps.setString(4, proveedor.getEmail());
            ps.setString(5, proveedor.getDireccion());
            ps.setInt(6, proveedor.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // e.printStackTrace(); // Descomentar para depurar
            if (e.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(null, "El nombre del proveedor ya existe.", "Error de Actualización", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "Error de base de datos al actualizar proveedor: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            return false;
        }
    }

    public boolean eliminarProveedor(int id) {
        String sql = "DELETE FROM proveedores WHERE id_proveedor=?";
        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error de base de datos al eliminar proveedor: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public List<MProveedor> listarProveedores() {
        List<MProveedor> proveedores = new ArrayList<>();
        String sql = "SELECT * FROM proveedores ORDER BY nombre";
        
        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                MProveedor p = new MProveedor();
                p.setId(rs.getInt("id_proveedor"));
                p.setNombre(rs.getString("nombre"));
                p.setContacto(rs.getString("contacto"));
                p.setTelefono(rs.getString("telefono"));
                p.setEmail(rs.getString("email"));
                p.setDireccion(rs.getString("direccion"));
                proveedores.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error de base de datos al listar proveedores: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return proveedores;
    }
    public MProveedor obtenerProveedor(int id) {
    String sql = "SELECT * FROM proveedores WHERE id_proveedor = ?";
    
    try (Connection con = conexion.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        
        ps.setInt(1, id); // Asegúrate de que el ID se esté estableciendo correctamente
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                MProveedor p = new MProveedor();
                p.setId(rs.getInt("id_proveedor"));
                p.setNombre(rs.getString("nombre"));
                p.setContacto(rs.getString("contacto"));
                p.setEmail(rs.getString("email"));
                p.setDireccion(rs.getString("direccion"));
                return p;
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return null; // Retorna null si no se encuentra el proveedor
}
    // -----------------------------------
    //Reporte
            public List<Mventas> listarVentas() {
        List<Mventas> ventas = new ArrayList<>();
        String sql = "SELECT id_ventas, id_producto,nombre, cantidad, total, fecha FROM ventas ORDER BY fecha DESC"; // Asumiendo tabla 'ventas'
        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Mventas v = new Mventas();
                v.setId(rs.getInt("id_ventas"));
                v.setIdProducto(rs.getInt("id_producto"));
                v.setNombreProducto(rs.getString("nombre"));
                v.setCantidad(rs.getInt("cantidad"));
                v.setSubtotal(rs.getDouble("total"));
                v.setFecha(rs.getTimestamp("fecha").toLocalDateTime()); // Convertir a LocalDateTime
                ventas.add(v);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error de base de datos al listar ventas: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return ventas;
    }
            public boolean registrarVenta(Mventas venta) {
    String sql = "INSERT INTO ventas (id_producto,nombre, cantidad, total, fecha) VALUES (?, ?, ?, ?, ? )";
    
    try (Connection con = conexion.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        
        ps.setInt(1, venta.getIdProducto());
        ps.setString(2, venta.getNombreProducto());
        ps.setInt(3, venta.getCantidad());
        ps.setDouble(4, venta.getSubtotal());
        ps.setTimestamp(5, java.sql.Timestamp.valueOf(venta.getFecha())); // Asegúrate de que la fecha esté en el formato correcto
        
        return ps.executeUpdate() > 0; // Retorna true si se insertó correctamente
    } catch (SQLException e) {
        e.printStackTrace();
        return false; // Retorna false si hubo un error
    }
}
        
public MEnviosD buscarEnvioPorId(int idEnvio) {
    MEnviosD envio = null;
    String sql = "SELECT * FROM envios_domicilio WHERE id = ?";
    try (Connection con = conexion.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, idEnvio);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                envio = new MEnviosD();
                envio.setId(rs.getInt("id"));
               // envio.setIdVenta(rs.getInt("id_ventas"));
                envio.setCliente(rs.getString("cliente"));
                envio.setDireccion(rs.getString("direccion"));
                envio.setEstado(rs.getString("estado"));
                envio.setFechaEnvio(rs.getDate("fecha_envio").toLocalDate());
                envio.setHoraEnvio(rs.getTime("hora_envio").toLocalTime());
                envio.setCostoEnvioBase(rs.getDouble("costo_envio"));
                envio.setNotas(rs.getString("notas"));
                envio.setProductos(cargarProductosDeEnvio(envio.getId()));
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return envio;
}


}
