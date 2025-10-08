package modelo;

/**
 * Autor: Gustavo
 */
public class Mproducto {
    private int id;
    private String nombre;
    private double precio;
    private int cantidad; 
    private String tipo;
    private int cantidadSeleccionada;
    private int idProveedor;
    
    public Mproducto() {}

    public Mproducto(int id, String nombre, double precio, int stock, String tipo, int idproveedor) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.tipo = tipo;
        this.cantidadSeleccionada = 0; 
        this.idProveedor = idproveedor;
    }
    
    public Mproducto(int id, String nombre, double precio, int cantidadStock, String tipo, int cantidadSeleccionada, int idproveedor) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidadStock;
        this.tipo = tipo;
        this.cantidadSeleccionada = cantidadSeleccionada;
        this.idProveedor = idproveedor;
    }
    public int getIdProveedor() {
        return idProveedor;
    }
    
    public void setIdProveedor(int idProveedor) {
        this.idProveedor = idProveedor;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public int getCantidadStock() { 
        return cantidad;
    }
    public void setCantidadStock(int cantidadStock) {
        this.cantidad = cantidadStock;
    }

    public int getCantidad() {
        return cantidad;
    }
    public void setCantidad(int cantidad) { 
        this.cantidad = cantidad;
    }

    public int getCantidadSeleccionada() { 
        return cantidadSeleccionada;
    }
    public void setCantidadSeleccionada(int cantidadSeleccionada) { // Setter para la cantidad seleccionada
        this.cantidadSeleccionada = cantidadSeleccionada;
    }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    
}
