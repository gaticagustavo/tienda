/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

/**
 *
 * @author GUSTAVO
 */
import Modelo.Mventas;
import Vistas.Reportes;
import Vistas.MenuPrincipal;
import modelo.Consultas;
import modelo.Mproducto;
import modelo.MEnviosD;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

public class ControlReportes implements ActionListener {
    private Reportes vistaReportes;
    private MenuPrincipal vistaMenu;
    private Consultas consultas;

    public ControlReportes(Reportes vistaReportes, MenuPrincipal vistaMenu, Consultas consultas) {
        this.vistaReportes = vistaReportes;
        this.vistaMenu = vistaMenu;
        this.consultas = consultas;

        this.vistaReportes.getBtnGenerarReporte().addActionListener(this);
        this.vistaReportes.getBtnRegresar().addActionListener(this);
    }

    public void iniciar() {
        vistaReportes.setTitle("Generación de Reportes");
        vistaReportes.setLocationRelativeTo(null);
        vistaReportes.setVisible(true);
        limpiarTabla();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vistaReportes.getBtnGenerarReporte()) {
            generarReporte();
        } else if (e.getSource() == vistaReportes.getBtnRegresar()) {
            regresar();
        }
    }

    private void generarReporte() {
    String tipoReporte = (String) vistaReportes.getCmbTipoReporte().getSelectedItem();
    DefaultTableModel modeloTabla = new DefaultTableModel();

    switch (tipoReporte) {
        case "Reporte de Ventas por Período":
            modeloTabla.setColumnIdentifiers(new String[]{"ID Venta", "ID Producto", "Nombre Producto", "Cantidad", "Subtotal", "Fecha"});
            List<Mventas> ventas = consultas.listarVentas(); // Asegúrate de que este método devuelva los datos correctos
            if (ventas.isEmpty()) {
                JOptionPane.showMessageDialog(vistaReportes, "No se encontraron ventas para el período.", "Información", JOptionPane.INFORMATION_MESSAGE);
            } else {
                for (Mventas venta : ventas) {
                    modeloTabla.addRow(new Object[]{
                        venta.getId(),
                        venta.getIdProducto(),
                        venta.getNombreProducto(),
                        venta.getCantidad(),
                        venta.getSubtotal(),
                        venta.getFecha()
                    });
                }
            }
            break;

        case "Reporte de Cantidad de Productos":
            modeloTabla.setColumnIdentifiers(new String[]{"ID", "Nombre", "Precio", "Cantidad Disponible", "Tipo"});
            List<Mproducto> productos = consultas.listar();
            for (Mproducto p : productos) {
                modeloTabla.addRow(new Object[]{p.getId(), p.getNombre(), p.getPrecio(), p.getCantidadStock(), p.getTipo()});
            }
            break;

        case "Reporte de Envíos por Estado":
            modeloTabla.setColumnIdentifiers(new String[]{"ID Envío", "Cliente", "Dirección", "Estado", "Fecha Envío", "Hora Envío", "Costo Base", "Notas", "Productos Resumen"});
            List<MEnviosD> envios = consultas.listarEnvios();
            for (MEnviosD e : envios) {
                modeloTabla.addRow(new Object[]{
                    e.getId(),
                    //e.getIdVenta(),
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
            break;

        default:
            JOptionPane.showMessageDialog(vistaReportes, "Tipo de reporte no reconocido.", "Error", JOptionPane.ERROR_MESSAGE);
            break;
    }
    vistaReportes.setModeloTabla(modeloTabla);
}


    private void limpiarTabla() {
        DefaultTableModel modeloTabla = new DefaultTableModel();
        vistaReportes.setModeloTabla(modeloTabla);
    }

    private void regresar() {
        vistaReportes.dispose();
        vistaMenu.setVisible(true);
    }
}
