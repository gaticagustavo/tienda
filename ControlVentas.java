package Controlador;

import Modelo.Mventas;
import Vistas.Ventas;
import Vistas.MenuPrincipal;
import modelo.Consultas;
import modelo.Mproducto;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;

public class ControlVentas implements ActionListener {
    private Ventas vistaVentas;
    private MenuPrincipal vistaMenuPrincipal;
    private Consultas consultas;
    private Mproducto productoSeleccionado;
    private double totalVenta;

    public ControlVentas(Ventas vista, MenuPrincipal menuPrincipal, Consultas consultas) {
        this.vistaVentas = vista;
        this.vistaMenuPrincipal = menuPrincipal;
        this.consultas = consultas;
        this.totalVenta = 0.0;

        this.vistaVentas.btnBuscar.addActionListener(this);
        this.vistaVentas.btnAgregar.addActionListener(this);
        this.vistaVentas.btnGenerarVe.addActionListener(this);
        this.vistaVentas.btnCancelar.addActionListener(this);
        this.vistaVentas.btnRegresar.addActionListener(this);
    }

    public void iniciar() {
        vistaVentas.setVisible(true);
        limpiarCamposProducto();
        ((DefaultTableModel) vistaVentas.tablaVenta.getModel()).setRowCount(0);
        vistaVentas.txtTotal.setText("0.00");
        totalVenta = 0.0;
    }

        @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vistaVentas.btnBuscar) {
            buscarProducto();
        } else if (e.getSource() == vistaVentas.btnAgregar) {
            agregarProductoAVenta();
        } else if (e.getSource() == vistaVentas.btnGenerarVe) {
           // System.out.println("DEBUG: 'Generar venta' button clicked. Calling generarVenta().");
            generarVenta();
        } else if (e.getSource() == vistaVentas.btnCancelar) {
            cancelarVenta();
        } else if (e.getSource() == vistaVentas.btnRegresar) {
            regresar();
        }
    }
    

    private void buscarProducto() {
        String nombreBuscado = vistaVentas.txtNomproducto.getText().trim();
        if (nombreBuscado.isEmpty()) {
            mostrarMensaje("Ingrese el nombre del producto a buscar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        productoSeleccionado = consultas.buscarPorNombre(nombreBuscado);

        if (productoSeleccionado != null) {
            vistaVentas.txtNomproducto.setText(productoSeleccionado.getNombre());
            vistaVentas.txtPrecio.setText(String.format("%.2f", productoSeleccionado.getPrecio()));
            mostrarMensaje("Producto encontrado: " + productoSeleccionado.getNombre() + 
                         "\nStock disponible: " + productoSeleccionado.getCantidadStock(), 
                         "Producto Encontrado", JOptionPane.INFORMATION_MESSAGE);
        } else {
            mostrarMensaje("Producto no encontrado.", "Error", JOptionPane.ERROR_MESSAGE);
            vistaVentas.txtPrecio.setText("");
            productoSeleccionado = null;
        }
    }

   private void agregarProductoAVenta() {
    if (productoSeleccionado == null) {
        mostrarMensaje("Primero busque y seleccione un producto.", "Advertencia", JOptionPane.WARNING_MESSAGE);
        return;
    }
    try {
        int cantidadSeleccionada = Integer.parseInt(vistaVentas.cmbCantidad.getSelectedItem().toString());
        if (cantidadSeleccionada <= 0) {
            mostrarMensaje("La cantidad debe ser mayor a cero.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (cantidadSeleccionada > productoSeleccionado.getCantidadStock()) {
            mostrarMensaje("No hay suficiente stock. Disponible: " + productoSeleccionado.getCantidadStock(), 
                         "Stock Insuficiente", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DefaultTableModel modelo = (DefaultTableModel) vistaVentas.tablaVenta.getModel();
        double subtotal = cantidadSeleccionada * productoSeleccionado.getPrecio(); // Calcular subtotal
        totalVenta += subtotal; // Actualizar totalVenta
        vistaVentas.txtTotal.setText(String.format("%.2f", totalVenta));

        // Verificar si el producto ya está en la tabla
        boolean productoYaEnTabla = false;
        for (int i = 0; i < modelo.getRowCount(); i++) {
            int idEnTabla = (int) modelo.getValueAt(i, 0); // Columna 0: Id del Producto
            if (idEnTabla == productoSeleccionado.getId()) {
                int cantidadActual = (int) modelo.getValueAt(i, 3); // Columna 3: Cantidad
                int nuevaCantidad = cantidadActual + cantidadSeleccionada;
                if (nuevaCantidad > productoSeleccionado.getCantidadStock()) {
                    mostrarMensaje("La cantidad total (" + nuevaCantidad + ") excede el stock disponible.", 
                                 "Stock Insuficiente", JOptionPane.WARNING_MESSAGE);
                    totalVenta -= subtotal; // Revertir el total sumado
                    vistaVentas.txtTotal.setText(String.format("%.2f", totalVenta));
                    return;
                }
                double nuevoSubtotal = nuevaCantidad * productoSeleccionado.getPrecio(); // Calcular nuevo subtotal
                modelo.setValueAt(nuevaCantidad, i, 3); 
                modelo.setValueAt(nuevoSubtotal, i, 4); 
                modelo.setValueAt(nuevoSubtotal, i, 5); 
                productoYaEnTabla = true;
                break;
            }
        }

        if (!productoYaEnTabla) {
            modelo.addRow(new Object[]{
                productoSeleccionado.getId(),
                productoSeleccionado.getNombre(),
                productoSeleccionado.getPrecio(),
                cantidadSeleccionada,
                subtotal,
                subtotal 
            });
        }

        limpiarCamposProducto();
    } catch (NumberFormatException e) {
        mostrarMensaje("Cantidad no válida.", "Error", JOptionPane.ERROR_MESSAGE);
    }
   }
    
    
            private void generarVenta() {
    try {
        DefaultTableModel modelo = (DefaultTableModel) vistaVentas.tablaVenta.getModel();
        if (modelo.getRowCount() == 0) {
            mostrarMensaje("No hay productos en la venta.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(vistaVentas,
            "¿Confirmar la venta por un total de $" + vistaVentas.txtTotal.getText() + "?",
            "Confirmar Venta", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean ventaExitosa = true;

            for (int i = 0; i < modelo.getRowCount(); i++) {
                int idProducto = (int) modelo.getValueAt(i, 0); 
                String nombreProducto = (String) modelo.getValueAt(i, 1); 
                int cantidad = (int) modelo.getValueAt(i, 3); 
                double precioUnitario = (double) modelo.getValueAt(i, 2); 
                double subtotal = (double) modelo.getValueAt(i, 4); 

                // Verificar que el producto existe
                if (!consultas.existeProducto(idProducto)) {
                    mostrarMensaje("El producto con ID " + idProducto + " no existe.", "Error", JOptionPane.ERROR_MESSAGE);
                    ventaExitosa = false;
                    break;
                }

                // Registrar la venta
                Mventas nuevaVenta = new Mventas();
                nuevaVenta.setIdProducto(idProducto);
                nuevaVenta.setNombreProducto(nombreProducto);
                nuevaVenta.setCantidad(cantidad);
                nuevaVenta.setPrecioUnitario(precioUnitario);
                nuevaVenta.setSubtotal(subtotal); // Se asigna el subtotal de la línea de producto
                nuevaVenta.setFecha(LocalDateTime.now());

                // Registrar la venta en la base de datos
                if (!consultas.registrarVenta(nuevaVenta)) {
                    ventaExitosa = false;
                    break;
                }

                // Actualizar el stock del producto
                if (!consultas.actualizarStock(idProducto, cantidad)) {
                    mostrarMensaje("Error al actualizar el stock del producto: " + nombreProducto, "Error", JOptionPane.ERROR_MESSAGE);
                    ventaExitosa = false;
                    break;
                }
            }

            if (ventaExitosa) {
                mostrarMensaje("Venta registrada y stock actualizado correctamente.", "Venta Exitosa", JOptionPane.INFORMATION_MESSAGE);
                iniciar(); // Reiniciar para nueva venta
            } else {
                mostrarMensaje("Error al registrar la venta o actualizar stock.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    } catch (Exception e) {
        e.printStackTrace(); 
        mostrarMensaje("Ocurrió un error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}






    private void cancelarVenta() {
        int confirm = JOptionPane.showConfirmDialog(vistaVentas, 
            "¿Cancelar la venta actual? Se perderán todos los productos agregados.",
            "Cancelar Venta", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            vistaVentas.dispose();
            vistaMenuPrincipal.setVisible(true);
        }
    }
    
    private void limpiarCamposProducto() {
        vistaVentas.txtNomproducto.setText("");
        vistaVentas.txtPrecio.setText("");
        vistaVentas.cmbCantidad.setSelectedIndex(0);
        productoSeleccionado = null;
    }

    private void mostrarMensaje(String mensaje, String titulo, int tipo) {
        JOptionPane.showMessageDialog(vistaVentas, mensaje, titulo, tipo);
    }

    private void regresar() {
        vistaVentas.dispose();  
        vistaMenuPrincipal.setVisible(true);
    }
}
