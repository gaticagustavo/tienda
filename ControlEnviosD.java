package Controlador;

import Vistas.EnviosD;
import Vistas.MenuPrincipal;
import modelo.Consultas;
import modelo.MEnviosD;
import modelo.Mproducto;
import Vistas.SeleccionProductos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ControlEnviosD implements ActionListener {
    private MEnviosD modeloEnviosD;
    private Consultas consultas;
    private EnviosD vistaEnviosD;
    private MenuPrincipal vistaMenu;

    public ControlEnviosD(MEnviosD modelo, Consultas consultas, EnviosD vista, MenuPrincipal menuPrincipal) {
        this.modeloEnviosD = modelo;
        this.consultas = consultas;
        this.vistaEnviosD = vista;
        this.vistaMenu = menuPrincipal;

        this.vistaEnviosD.getBtnRegistrar().addActionListener(this);
        this.vistaEnviosD.getBtnActualizar().addActionListener(this);
        this.vistaEnviosD.getBtnEliminar().addActionListener(this);
        this.vistaEnviosD.getBtnLimpiar().addActionListener(this);
        this.vistaEnviosD.getBtnRegresar().addActionListener(this);
        this.vistaEnviosD.getBtnSeleccionProductos().addActionListener(this);
        this.vistaEnviosD.getBtnCargarDatos().addActionListener(this); 

        this.vistaEnviosD.getTablaEnvios().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarDatosSeleccionadosATextFields();
            }
        });
    }

    public void iniciar() {
        vistaEnviosD.setTitle("Gestión de Envíos a Domicilio");
        vistaEnviosD.setLocationRelativeTo(null);
        vistaEnviosD.setVisible(true);
        cargarTablaEnvios();
        limpiarCampos();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vistaEnviosD.getBtnRegistrar()) {
            registrarEnvio();
        } else if (e.getSource() == vistaEnviosD.getBtnActualizar()) {
            actualizarEnvio();
        } else if (e.getSource() == vistaEnviosD.getBtnEliminar()) {
            eliminarEnvio();
        } else if (e.getSource() == vistaEnviosD.getBtnLimpiar()) {
            limpiarCampos();
        } else if (e.getSource() == vistaEnviosD.getBtnRegresar()) {
            regresar();
        } else if (e.getSource() == vistaEnviosD.getBtnSeleccionProductos()) {
            seleccionarProductos();
        } else if (e.getSource() == vistaEnviosD.getBtnCargarDatos()) {
            cargarDatosSeleccionadosATextFields();
        }
    }

 private void registrarEnvio() {
    if (!validarCampos()) return;
    if (modeloEnviosD.getProductos().isEmpty()) {
        JOptionPane.showMessageDialog(vistaEnviosD, "Debe seleccionar al menos un producto para el envío.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
        return;
    }

    asignarDatosModeloDesdeVista();

    if (consultas.registrarEnvio(modeloEnviosD)) {
        // Después de registrar el envío principal, registrar los productos asociados
        if (consultas.registrarProductosEnvio(modeloEnviosD.getId(), modeloEnviosD.getProductos())) {
            JOptionPane.showMessageDialog(vistaEnviosD, "Envío registrado exitosamente.");
            cargarTablaEnvios();
            limpiarCampos();
        } else {
            consultas.eliminarEnvio(modeloEnviosD.getId());
            JOptionPane.showMessageDialog(vistaEnviosD, "Error al registrar los productos del envío. Se ha revertido la operación.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    } else {
        JOptionPane.showMessageDialog(vistaEnviosD, "Error al registrar el envío principal.", "Error", JOptionPane.ERROR_MESSAGE);
    }
}




   private void actualizarEnvio() {
    int filaSeleccionada = vistaEnviosD.getTablaEnvios().getSelectedRow();
    if (filaSeleccionada == -1) {
        JOptionPane.showMessageDialog(vistaEnviosD, "Seleccione un envío de la tabla para actualizar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
        return;
    }
    if (!validarCampos()) return;

    asignarDatosModeloDesdeVista();
    modeloEnviosD.setId((int) vistaEnviosD.getTablaEnvios().getValueAt(filaSeleccionada, 0)); // Asegúrate de que el ID se esté estableciendo correctamente

    if (consultas.actualizarEnvio(modeloEnviosD)) {
        JOptionPane.showMessageDialog(vistaEnviosD, "Envío actualizado exitosamente.");
        cargarTablaEnvios();
        limpiarCampos();
    } else {
        JOptionPane.showMessageDialog(vistaEnviosD, "Error al actualizar el envío.", "Error", JOptionPane.ERROR_MESSAGE);
    }
}


    private void eliminarEnvio() {
        int filaSeleccionada = vistaEnviosD.getTablaEnvios().getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(vistaEnviosD, "Seleccione un envío de la tabla para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int idEnvio = (int) vistaEnviosD.getTablaEnvios().getValueAt(filaSeleccionada, 0);
            String cliente = (String) vistaEnviosD.getTablaEnvios().getValueAt(filaSeleccionada, 2);

            int confirm = JOptionPane.showConfirmDialog(vistaEnviosD, "¿Está seguro de eliminar el envío de " + cliente + " (ID: " + idEnvio + ")?\nEsto devolverá el stock de los productos asociados.", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (consultas.eliminarEnvio(idEnvio)) {
                    JOptionPane.showMessageDialog(vistaEnviosD, "Envío eliminado exitosamente y stock devuelto.");
                    cargarTablaEnvios();
                    limpiarCampos();
                } else {
                    JOptionPane.showMessageDialog(vistaEnviosD, "Error al eliminar el envío.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vistaEnviosD, "Error inesperado al eliminar el envío: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void cargarTablaEnvios() {
    DefaultTableModel modeloTabla = (DefaultTableModel) vistaEnviosD.getTablaEnvios().getModel();
    modeloTabla.setRowCount(0);
    List<MEnviosD> envios = consultas.listarEnvios(); // Fetch latest data from the database
    for (MEnviosD e : envios) {
        modeloTabla.addRow(new Object[]{
            e.getId(),
            e.getCliente(),
            e.getDireccion(),
            e.getEstado(),
            e.getFechaEnvio(),
            e.getHoraEnvio(),
            e.getCostoEnvioBase(),
            e.getNotas(),
            e.getProductosResumen() 
        });
    }
}

    private void limpiarCampos() {
        vistaEnviosD.getTxtCliente().setText("");
        vistaEnviosD.getTxtDireccion().setText("");
        vistaEnviosD.getTxtFecha().setText("");
        vistaEnviosD.getTxtHora().setText("");
        vistaEnviosD.getTxtCosto().setText("");
        vistaEnviosD.getTxtinota().setText("");
        vistaEnviosD.getCmbEstado().setSelectedItem("Pendiente");
        vistaEnviosD.getTablaEnvios().clearSelection();
        modeloEnviosD.setProductos(new ArrayList<>()); 
        actualizarTablaProductos(); 
        actualizarTotal(); 
    }

    private boolean validarCampos() {
        
        if (vistaEnviosD.getTxtCliente().getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(vistaEnviosD, "El campo 'Cliente' no puede estar vacío.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (vistaEnviosD.getTxtDireccion().getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(vistaEnviosD, "El campo 'Dirección' no puede estar vacío.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        String fechaStr = vistaEnviosD.getTxtFecha().getText().trim();
        if (fechaStr.isEmpty()) {
            JOptionPane.showMessageDialog(vistaEnviosD, "El campo 'Fecha' no puede estar vacío.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try {
            LocalDate.parse(fechaStr);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(vistaEnviosD, "El formato de la 'Fecha' es inválido. Use YYYY-MM-DD.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        String horaStr = vistaEnviosD.getTxtHora().getText().trim();
        if (horaStr.isEmpty()) {
            JOptionPane.showMessageDialog(vistaEnviosD, "El campo 'Hora' no puede estar vacío.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try {
            LocalTime.parse(horaStr);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(vistaEnviosD, "El formato de la 'Hora' es inválido. Use HH:MM:SS.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        String costoStr = vistaEnviosD.getTxtCosto().getText().trim();
        if (costoStr.isEmpty()) {
            JOptionPane.showMessageDialog(vistaEnviosD, "El campo 'Costo Envío' no puede estar vacío.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try {
            double costo = Double.parseDouble(costoStr);
            if (costo < 0) {
                JOptionPane.showMessageDialog(vistaEnviosD, "El 'Costo Envío' no puede ser negativo.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(vistaEnviosD, "El campo 'Costo Envío' debe ser un número decimal válido.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    private void asignarDatosModeloDesdeVista() {
       // modeloEnviosD.setIdVenta(Integer.parseInt(vistaEnviosD.getTxtidVenta().getText().trim()));
        modeloEnviosD.setCliente(vistaEnviosD.getTxtCliente().getText().trim());
        modeloEnviosD.setDireccion(vistaEnviosD.getTxtDireccion().getText().trim());
        modeloEnviosD.setEstado(vistaEnviosD.getCmbEstado().getSelectedItem().toString());
        modeloEnviosD.setFechaEnvio(LocalDate.parse(vistaEnviosD.getTxtFecha().getText().trim()));
        modeloEnviosD.setHoraEnvio(LocalTime.parse(vistaEnviosD.getTxtHora().getText().trim()));
        modeloEnviosD.setCostoEnvioBase(Double.parseDouble(vistaEnviosD.getTxtCosto().getText().trim()));
        modeloEnviosD.setNotas(vistaEnviosD.getTxtinota().getText().trim());
    }

    private void cargarDatosSeleccionadosATextFields() {
    int filaSeleccionada = vistaEnviosD.getTablaEnvios().getSelectedRow();
    if (filaSeleccionada != -1) {
        int idEnvio = (int) vistaEnviosD.getTablaEnvios().getValueAt(filaSeleccionada, 0);
        MEnviosD selectedEnvio = consultas.buscarEnvioPorId(idEnvio); 
        
        if (selectedEnvio != null) {
            vistaEnviosD.getTxtCliente().setText(selectedEnvio.getCliente());
            vistaEnviosD.getTxtDireccion().setText(selectedEnvio.getDireccion());
            vistaEnviosD.getCmbEstado().setSelectedItem(selectedEnvio.getEstado());
            vistaEnviosD.getTxtFecha().setText(selectedEnvio.getFechaEnvio().toString());
            vistaEnviosD.getTxtHora().setText(selectedEnvio.getHoraEnvio().toString());
            vistaEnviosD.getTxtCosto().setText(String.valueOf(selectedEnvio.getCostoEnvioBase()));
            vistaEnviosD.getTxtinota().setText(selectedEnvio.getNotas());
            
            List<Mproducto> productosDelEnvio = consultas.cargarProductosDeEnvio(idEnvio);
            modeloEnviosD.setProductos(productosDelEnvio); 
            actualizarTablaProductos(); 
            actualizarTotal(); 
        } else {
            JOptionPane.showMessageDialog(vistaEnviosD, "No se pudo cargar la información completa del envío.", "Error", JOptionPane.ERROR_MESSAGE);
            limpiarCampos(); 
        }
    }
}

    private void seleccionarProductos() {
    SeleccionProductos dialogo = new SeleccionProductos(vistaEnviosD, true);
    dialogo.cargarProductos(consultas.listar());
    dialogo.setVisible(true);
    
    List<Mproducto> seleccionados = dialogo.getProductosSeleccionados();
    if (!seleccionados.isEmpty()) {
        modeloEnviosD.setProductos(seleccionados);
        actualizarTablaProductos();
        actualizarTotal();
    }
}


    private void actualizarTablaProductos() {
    DefaultTableModel model = (DefaultTableModel) vistaEnviosD.getTablaProductosSeleccionados().getModel();
    model.setRowCount(0); // Limpiar filas existentes en la tabla

    for (Mproducto p : modeloEnviosD.getProductos()) {
        model.addRow(new Object[]{
            p.getId(),
            p.getNombre(),
            p.getPrecio(),
            p.getCantidadSeleccionada(), // Mostrar la cantidad seleccionada por el usuario
            p.getPrecio() * p.getCantidadSeleccionada() // Calcular y mostrar el subtotal
        });
    }
}

    private void actualizarTotal() {
        double baseCost = 0.0;
        try {
            String costoText = vistaEnviosD.getTxtCosto().getText().trim();
            if (!costoText.isEmpty()) {
                baseCost = Double.parseDouble(costoText);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(vistaEnviosD, "El 'Costo Envío' no es un número válido. Se usará 0.0 para el cálculo total.", "Advertencia", JOptionPane.WARNING_MESSAGE);
        }
        modeloEnviosD.setCostoEnvioBase(baseCost); 

        double total = modeloEnviosD.calcularCostoTotal();
        vistaEnviosD.getLblTotal().setText(String.format("$%.2f", total));
    }

    private void regresar() {
        vistaEnviosD.dispose();
        vistaMenu.setVisible(true);
    }
}
