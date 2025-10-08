package Vistas;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import modelo.Mproducto;

public class SeleccionProductos extends JDialog {
    private final ProductoTableModel modelo;
    private final JTable tablaProductos;
    private final List<Mproducto> productosSeleccionados = new ArrayList<>();

    public SeleccionProductos(Frame parent, boolean modal) {
        super(parent, modal);
        setTitle("Seleccionar Productos");
        setSize(600, 400);
        setLocationRelativeTo(parent);
        
        // Modelo de tabla personalizado
        modelo = new ProductoTableModel();
        tablaProductos = new JTable(modelo);
        
        // Configurar editor para la columna de cantidad
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(0, 0, 1000, 1));
        tablaProductos.getColumnModel().getColumn(3).setCellEditor(new SpinnerEditor(spinner));

        // Configurar botones
        JButton btnAceptar = new JButton("Aceptar");
        btnAceptar.addActionListener(e -> aceptarSeleccion());
        
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> cancelarSeleccion());

        // Diseño
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(btnCancelar);
        panelBotones.add(btnAceptar);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(new JScrollPane(tablaProductos), BorderLayout.CENTER);
        getContentPane().add(panelBotones, BorderLayout.SOUTH);
    }

    private void aceptarSeleccion() {
        productosSeleccionados.clear();
        for (int i = 0; i < modelo.getRowCount(); i++) {
            int cantidad = (Integer) modelo.getValueAt(i, 3);
            if (cantidad > 0) {
                Mproducto p = modelo.getProductoAt(i);
                p.setCantidadSeleccionada(cantidad);
                productosSeleccionados.add(p);
            }
        }
        dispose();
    }

    private void cancelarSeleccion() {
        productosSeleccionados.clear();
        dispose();
    }

    public void cargarProductos(List<Mproducto> productos) {
        modelo.setProductos(productos);
    }

    public List<Mproducto> getProductosSeleccionados() {
        return new ArrayList<>(productosSeleccionados);
    }

    // Clase interna para el TableModel
    private static class ProductoTableModel extends AbstractTableModel {
        private List<Mproducto> productos = new ArrayList<>();
        private final String[] columnas = {"ID", "Nombre", "Precio Unit.", "Cantidad"};

        @Override
        public int getRowCount() {
            return productos.size();
        }

        @Override
        public int getColumnCount() {
            return columnas.length;
        }

        @Override
        public Object getValueAt(int row, int col) {
            Mproducto p = productos.get(row);
            return switch (col) {
                case 0 -> p.getId();
                case 1 -> p.getNombre();
                case 2 -> p.getPrecio();
                case 3 -> p.getCantidadSeleccionada();
                default -> null;
            };
        }

        @Override
        public String getColumnName(int col) {
            return columnas[col];
        }

        @Override
        public Class<?> getColumnClass(int col) {
            return col == 3 ? Integer.class : Object.class;
        }

        @Override
        public boolean isCellEditable(int row, int col) {
            return col == 3;
        }

        @Override
        public void setValueAt(Object value, int row, int col) {
            if (col == 3) {
                productos.get(row).setCantidadSeleccionada((Integer) value);
                fireTableCellUpdated(row, col);
            }
        }

        public void setProductos(List<Mproducto> productos) {
            this.productos = new ArrayList<>(productos);
            fireTableDataChanged();
        }

        public Mproducto getProductoAt(int row) {
            return productos.get(row);
        }
    }

    // Editor personalizado para Spinner
    private static class SpinnerEditor extends DefaultCellEditor {
        public SpinnerEditor(JSpinner spinner) {
            super(new JTextField());
            this.editorComponent = spinner;
            this.delegate = new EditorDelegate() {
                @Override
                public void setValue(Object value) {
                    spinner.setValue(value);
                }

                @Override
                public Object getCellEditorValue() {
                    return spinner.getValue();
                }
            };
            spinner.addChangeListener(e -> delegate.stopCellEditing());
        }
    }
}
