package controlador;

import Modelo.MProveedor;
import Vistas.MenuPrincipal;
import modelo.Consultas;
import modelo.Mproducto;
import Vistas.Producto;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class ControlProducto implements ActionListener {
    private Mproducto modeloProducto;
    private Consultas consultas;
    private Producto vistaProducto;
    private MenuPrincipal vistaMenu;
    private DefaultTableModel modeloTabla;

    public ControlProducto(Mproducto modelo, Consultas consultas, Producto vista, MenuPrincipal menuPrincipal) {
        this.modeloProducto = modelo;
        this.consultas = consultas;
        this.vistaProducto = vista;
        this.vistaMenu = menuPrincipal;
        
        // Inicializar el modelo de tabla
        modeloTabla = new DefaultTableModel(new Object [][]{},
            new String[]{"Id","Nombre","Precio","Cantidad","Tipo","Proveedor"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vistaProducto.tabla.setModel(modeloTabla);
        
        // Configurar listeners
        this.vistaProducto.btnAgregar.addActionListener(this);
        this.vistaProducto.btnEliminar.addActionListener(this);
        this.vistaProducto.btnlimpiar.addActionListener(this);
        this.vistaProducto.btnactualizar.addActionListener(this);
        this.vistaProducto.btnregresar.addActionListener(this);
    }

    public void iniciar() {
        vistaProducto.setTitle("Productos - Verdulería");
        vistaProducto.setLocationRelativeTo(null);
        cargarProveedores();
        cargarTabla();
        vistaProducto.setVisible(true);
    }

    private void cargarProveedores() {
        vistaProducto.getCbProveedor().removeAllItems();
        vistaProducto.getCbProveedor().addItem("Seleccione un proveedor");
        
        List<MProveedor> proveedores = consultas.listarProveedores();
        if (proveedores.isEmpty()) {
            JOptionPane.showMessageDialog(vistaProducto, 
                "No hay proveedores registrados. Por favor registre proveedores primero.",
                "Advertencia", JOptionPane.WARNING_MESSAGE);
        } else {
            for (MProveedor prov : proveedores) {
                vistaProducto.getCbProveedor().addItem(prov.toString());
            }
        }
    }

    private void cargarTabla() {
    modeloTabla.setRowCount(0);
    List<Mproducto> productos = consultas.listar();
    
    for (Mproducto producto : productos) {
        MProveedor prov = consultas.obtenerProveedor(producto.getIdProveedor());
        String nombreProveedor = prov != null ? prov.getNombre() : "Sin proveedor";
        
        modeloTabla.addRow(new Object[]{
            producto.getId(),
            producto.getNombre(),
            producto.getPrecio(),
            producto.getCantidadStock(),
            producto.getTipo(),
            nombreProveedor
        });
    }
        
        // Ajustar ancho de columnas
        vistaProducto.tabla.getColumnModel().getColumn(0).setPreferredWidth(30);  // ID
        vistaProducto.tabla.getColumnModel().getColumn(1).setPreferredWidth(150); // Nombre
        vistaProducto.tabla.getColumnModel().getColumn(2).setPreferredWidth(60);  // Precio
        vistaProducto.tabla.getColumnModel().getColumn(3).setPreferredWidth(60);  // Cantidad
        vistaProducto.tabla.getColumnModel().getColumn(4).setPreferredWidth(80);  // Tipo
        vistaProducto.tabla.getColumnModel().getColumn(5).setPreferredWidth(150); // Proveedor
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vistaProducto.btnAgregar) {
            agregarProducto();
        } else if (e.getSource() == vistaProducto.btnEliminar) {
            eliminarProducto();
        } else if (e.getSource() == vistaProducto.btnlimpiar) {
            limpiarCampos();
        } else if (e.getSource() == vistaProducto.btnactualizar) {
            actualizarProducto();
        } else if (e.getSource() == vistaProducto.btnregresar) {
            regresarMenu();
        }
    }

    private void agregarProducto() {
        if (!validarCampos()) return;
        
        asignarDatosModelo();
        
        if (productoExiste(modeloProducto.getNombre())) {
            JOptionPane.showMessageDialog(vistaProducto, 
                "El producto ya existe. Use el botón Actualizar para modificarlo.", 
                "Producto existente", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (consultas.registrar(modeloProducto)) {
            JOptionPane.showMessageDialog(vistaProducto, "Producto registrado exitosamente");
            cargarTabla();
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(vistaProducto, "Error al registrar el producto", 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarProducto() {
        if (!validarCampos()) return;
        
        asignarDatosModelo();
        
        if (!productoExiste(modeloProducto.getNombre())) {
            JOptionPane.showMessageDialog(vistaProducto, 
                "El producto no existe. Use el botón Agregar para registrarlo.", 
                "Producto no encontrado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirmacion = JOptionPane.showConfirmDialog(vistaProducto, 
            "¿Está seguro de actualizar este producto?", 
            "Confirmar actualización", JOptionPane.YES_NO_OPTION);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            if (consultas.actualizar(modeloProducto)) {
                JOptionPane.showMessageDialog(vistaProducto, "Producto actualizado exitosamente");
                cargarTabla();
                limpiarCampos();
            } else {
                JOptionPane.showMessageDialog(vistaProducto, "Error al actualizar el producto", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void eliminarProducto() {
        String nombreProducto = vistaProducto.txtnombre.getText().trim();
        
        if (nombreProducto.isEmpty()) {
            JOptionPane.showMessageDialog(vistaProducto, 
                "Ingrese el nombre del producto a eliminar", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!productoExiste(nombreProducto)) {
            JOptionPane.showMessageDialog(vistaProducto, 
                "El producto no existe", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirmacion = JOptionPane.showConfirmDialog(vistaProducto, 
            "¿Está seguro de eliminar el producto: " + nombreProducto + "?", 
            "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            if (consultas.eliminarPorNombre(nombreProducto)) {
                JOptionPane.showMessageDialog(vistaProducto, "Producto eliminado exitosamente");
                cargarTabla();
                limpiarCampos();
            } else {
                JOptionPane.showMessageDialog(vistaProducto, "Error al eliminar el producto", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarCampos() {
        vistaProducto.txtnombre.setText("");
        vistaProducto.txtprecio.setText("");
        vistaProducto.txtcantidad.setText("");
        vistaProducto.getRbFruta().setSelected(false);
        vistaProducto.getRbVerdura().setSelected(false);
        vistaProducto.getCbProveedor().setSelectedIndex(0);
        vistaProducto.txtnombre.requestFocus();
    }

    private void regresarMenu() {
        vistaProducto.dispose();
        vistaMenu.setVisible(true);
    }

    private boolean validarCampos() {
        try {
            String nombre = vistaProducto.txtnombre.getText().trim();
            String precio = vistaProducto.txtprecio.getText().trim();
            String cantidad = vistaProducto.txtcantidad.getText().trim();
            
            if (nombre.isEmpty() || precio.isEmpty() || cantidad.isEmpty()) {
                JOptionPane.showMessageDialog(vistaProducto, 
                    "Todos los campos son obligatorios", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            if (!vistaProducto.getRbFruta().isSelected() && !vistaProducto.getRbVerdura().isSelected()) {
                JOptionPane.showMessageDialog(vistaProducto, 
                    "Seleccione un tipo de producto (Fruta o Verdura)", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            if (vistaProducto.getCbProveedor().getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(vistaProducto, 
                    "Seleccione un proveedor", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            // Validar que precio y cantidad sean números válidos
            Double.parseDouble(precio);
            Integer.parseInt(cantidad);
            
            return true;
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(vistaProducto, 
                "Precio y cantidad deben ser valores numéricos válidos", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

   private void asignarDatosModelo() {
    modeloProducto.setNombre(vistaProducto.txtnombre.getText().trim());
    modeloProducto.setPrecio(Double.parseDouble(vistaProducto.txtprecio.getText()));
    modeloProducto.setCantidadStock(Integer.parseInt(vistaProducto.txtcantidad.getText()));
    
    if (vistaProducto.getRbFruta().isSelected()) {
        modeloProducto.setTipo("Fruta");
    } else if (vistaProducto.getRbVerdura().isSelected()) {
        modeloProducto.setTipo("Verdura");
    }
    
    // Obtener el proveedor seleccionado
    String proveedorSeleccionado = (String) vistaProducto.getCbProveedor().getSelectedItem();
    if (proveedorSeleccionado != null && vistaProducto.getCbProveedor().getSelectedIndex() > 0) {
        // Extraer el ID del proveedor de la cadena
        int idProveedor = Integer.parseInt(proveedorSeleccionado.split(" - ")[0]);
        modeloProducto.setIdProveedor(idProveedor);
    }
}


    private boolean productoExiste(String nombre) {
        List<Mproducto> productos = consultas.listar();
        for (Mproducto p : productos) {
            if (p.getNombre().equalsIgnoreCase(nombre)) {
                modeloProducto.setId(p.getId()); // Para actualización
                return true;
            }
        }
        return false;
    }
}
