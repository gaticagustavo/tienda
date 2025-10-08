package Controlador;

import Modelo.MProveedor;
import Vistas.MenuPrincipal;
import Vistas.Proveedores;
import modelo.Consultas;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class ControlProveedor implements ActionListener, ListSelectionListener {
    private MProveedor modeloProveedor;
    private Consultas consultas;
    private Proveedores vistaProveedor;
   private MenuPrincipal vistaMenu;

    public ControlProveedor(MProveedor modelo, Consultas consultas, Proveedores vista,MenuPrincipal menuPrincipal) {
        this.modeloProveedor = modelo;
        this.consultas = consultas;
        this.vistaProveedor = vista;
        this.vistaMenu = menuPrincipal;
        
        // Asignar ActionListeners a los botones de la vista
        this.vistaProveedor.getBtnAgregar().addActionListener(this);
        this.vistaProveedor.getBtnActualizar().addActionListener(this);
        this.vistaProveedor.getBtnEliminar().addActionListener(this);
        //this.vistaProveedor.getBtnLimpiar().addActionListener(this);
        this.vistaProveedor.getBtnRegresar().addActionListener(this);

        this.vistaProveedor.getTablaProveedores().getSelectionModel().addListSelectionListener(this);
    }

    public void iniciar() {
        vistaProveedor.setTitle("Gestión de Proveedores");
        vistaProveedor.setLocationRelativeTo(null);
        vistaProveedor.setVisible(true);
        cargarTablaProveedores();
        limpiarCampos();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vistaProveedor.getBtnAgregar()) {
            agregarProveedor();
        } else if (e.getSource() == vistaProveedor.getBtnActualizar()) {
            actualizarProveedor();
        } else if (e.getSource() == vistaProveedor.getBtnEliminar()) {
            eliminarProveedor();
       // } else if (e.getSource() == vistaProveedor.getBtnLimpiar()) {
         //   limpiarCampos();
        } else if (e.getSource() == vistaProveedor.getBtnRegresar()) {
            regresar();
        }
    }
    @Override
    public void valueChanged(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) { // Asegura que el evento se dispare solo una vez al soltar el clic
            cargarDatosSeleccionadosATextFields();
        }
    }

    private void agregarProveedor() {
        if (!validarCampos()) return;

        asignarDatosModeloDesdeVista();

        if (consultas.registrarProveedor(modeloProveedor)) {
            JOptionPane.showMessageDialog(vistaProveedor, "Proveedor registrado exitosamente.");
            cargarTablaProveedores();
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(vistaProveedor, "Error al registrar el proveedor. Puede que el nombre ya exista.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarProveedor() {
        int filaSeleccionada = vistaProveedor.getTablaProveedores().getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(vistaProveedor, "Seleccione un proveedor de la tabla para actualizar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validarCampos()) return;

        int idProveedor = (int) vistaProveedor.getTablaProveedores().getValueAt(filaSeleccionada, 0);
        asignarDatosModeloDesdeVista();
        modeloProveedor.setId(idProveedor);

        if (consultas.actualizarProveedor(modeloProveedor)) {
            JOptionPane.showMessageDialog(vistaProveedor, "Proveedor actualizado exitosamente.");
            cargarTablaProveedores();
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(vistaProveedor, "Error al actualizar el proveedor. Puede que el nombre ya exista.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarProveedor() {
        int filaSeleccionada = vistaProveedor.getTablaProveedores().getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(vistaProveedor, "Seleccione un proveedor de la tabla para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idProveedor = (int) vistaProveedor.getTablaProveedores().getValueAt(filaSeleccionada, 0);
        String nombreProveedor = (String) vistaProveedor.getTablaProveedores().getValueAt(filaSeleccionada, 1);

        int confirm = JOptionPane.showConfirmDialog(vistaProveedor,
                "¿Está seguro de eliminar al proveedor '" + nombreProveedor + "' (ID: " + idProveedor + ")?",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (consultas.eliminarProveedor(idProveedor)) {
                JOptionPane.showMessageDialog(vistaProveedor, "Proveedor eliminado exitosamente.");
                cargarTablaProveedores();
                limpiarCampos();
            } else {
                JOptionPane.showMessageDialog(vistaProveedor, "Error al eliminar el proveedor.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cargarTablaProveedores() {
        DefaultTableModel modeloTabla = (DefaultTableModel) vistaProveedor.getTablaProveedores().getModel();
        modeloTabla.setRowCount(0); // Limpiar tabla

        List<MProveedor> proveedores = consultas.listarProveedores();
        for (MProveedor p : proveedores) {
            modeloTabla.addRow(new Object[]{
                    p.getId(),
                    p.getNombre(),
                    p.getContacto(),
                    p.getTelefono(),
                    p.getEmail(),
                    p.getDireccion()
            });
        }
    }

    private void limpiarCampos() {
        vistaProveedor.getTxtnombre().setText("");
        vistaProveedor.getTxtContacto().setText("");
        vistaProveedor.getTxtTelefono().setText("");
        vistaProveedor.getTxtEmail().setText("");
        vistaProveedor.getTxtDireccion().setText("");
        vistaProveedor.getTablaProveedores().clearSelection(); // seleccionar cualquier fila
    }

    private boolean validarCampos() {
        if (vistaProveedor.getTxtnombre().getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(vistaProveedor, "El campo 'Nombre' es obligatorio.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void asignarDatosModeloDesdeVista() {
        modeloProveedor.setNombre(vistaProveedor.getTxtnombre().getText().trim());
        modeloProveedor.setContacto(vistaProveedor.getTxtContacto().getText().trim());
        modeloProveedor.setTelefono(vistaProveedor.getTxtTelefono().getText().trim());
        modeloProveedor.setEmail(vistaProveedor.getTxtEmail().getText().trim());
        modeloProveedor.setDireccion(vistaProveedor.getTxtDireccion().getText().trim());
    }

    private void cargarDatosSeleccionadosATextFields() {
        int filaSeleccionada = vistaProveedor.getTablaProveedores().getSelectedRow();
        if (filaSeleccionada != -1) {
            vistaProveedor.getTxtnombre().setText(vistaProveedor.getTablaProveedores().getValueAt(filaSeleccionada, 1).toString());
            vistaProveedor.getTxtContacto().setText(vistaProveedor.getTablaProveedores().getValueAt(filaSeleccionada, 2).toString());
            vistaProveedor.getTxtTelefono().setText(vistaProveedor.getTablaProveedores().getValueAt(filaSeleccionada, 3).toString());
            vistaProveedor.getTxtEmail().setText(vistaProveedor.getTablaProveedores().getValueAt(filaSeleccionada, 4).toString());
            vistaProveedor.getTxtDireccion().setText(vistaProveedor.getTablaProveedores().getValueAt(filaSeleccionada, 5).toString());
        }
    }
private void regresar() {
        vistaProveedor.dispose();  
        vistaMenu.setVisible(true);
    }
   
}
