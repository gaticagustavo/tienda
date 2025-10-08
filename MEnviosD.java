package modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class MEnviosD {
    private int id;
    private String cliente;
    private String direccion;
    private String estado;
    private LocalDate fechaEnvio;
    private LocalTime horaEnvio;
    private double costoEnvioBase; 
    private String notas;
    private List<Mproducto> productos; // Lista de productos seleccionados para este envío

    // Constructor vacío
    public MEnviosD() {
        this.productos = new ArrayList<>(); // Inicializar la lista de productos
    }

    // Constructor completo
    public MEnviosD(int id, String cliente, String direccion, String estado, LocalDate fechaEnvio, LocalTime horaEnvio, double costoEnvioBase, String notas) {
        this.id = id;
        this.cliente = cliente;
        this.direccion = direccion;
        this.estado = estado;
        this.fechaEnvio = fechaEnvio;
        this.horaEnvio = horaEnvio;
        this.costoEnvioBase = costoEnvioBase;
        this.notas = notas;
        this.productos = new ArrayList<>(); // Inicializar la lista de productos
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDate getFechaEnvio() { return fechaEnvio; }
    public void setFechaEnvio(LocalDate fechaEnvio) { this.fechaEnvio = fechaEnvio; }

    public LocalTime getHoraEnvio() { return horaEnvio; }
    public void setHoraEnvio(LocalTime horaEnvio) { this.horaEnvio = horaEnvio; }

    public double getCostoEnvioBase() { return costoEnvioBase; }
    public void setCostoEnvioBase(double costoEnvioBase) { this.costoEnvioBase = costoEnvioBase; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }

    public List<Mproducto> getProductos() { return productos; }
    public void setProductos(List<Mproducto> productos) { this.productos = productos; }

    public String getProductosResumen() {
        if (productos == null || productos.isEmpty()) {
            return "Sin productos";
        }
        
        StringBuilder resumen = new StringBuilder();
        for (Mproducto p : productos) {
            resumen.append(p.getNombre())
                  .append(" (")
                  .append(p.getCantidadSeleccionada())
                  .append("), ");
        }
        return resumen.substring(0, resumen.length() - 2);
    }
    
    public double calcularCostoTotal() {
        double totalProductos = productos.stream()
            .mapToDouble(p -> p.getPrecio() * p.getCantidadSeleccionada())
            .sum();
        return totalProductos + costoEnvioBase;
    }
}
