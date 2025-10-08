package Modelo;

import java.time.LocalDate;
import java.util.List;
import java.util.HashMap;

/**
 * Modelo para manejar los reportes del sistema
 */
public class MReportes {
    
    public static final String REPORTE_VENTAS = "Reporte de Ventas";
    public static final String REPORTE_STOCK = "Reporte de Stock";
    public static final String REPORTE_ENVIOS = "Reporte de Envíos";
    public static final String REPORTE_FINANCIERO = "Reporte Financiero";
    
    private String tipoReporte;
    private LocalDate fechaInicio;
    //private LocalDate fechaFin;
    private HashMap<String, List<?>> datos; 
    
    public MReportes() {
        this.datos = new HashMap<>();
    }
    
    public MReportes(String tipoReporte) {
        this();
        this.tipoReporte = tipoReporte;
    }
    
    public MReportes(String tipoReporte, LocalDate fechaInicio, LocalDate fechaFin) {
        this(tipoReporte);
        this.fechaInicio = fechaInicio;
        //this.fechaFin = fechaFin;
    }
    
    public String getTipoReporte() {
        return tipoReporte;
    }

    public void setTipoReporte(String tipoReporte) {
        this.tipoReporte = tipoReporte;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    /*public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }*/
    
    // Métodos para manejar datos
    public void agregarDatos(String clave, List<?> datos) {
        this.datos.put(clave, datos);
    }
    
    public List<?> obtenerDatos(String clave) {
        return this.datos.get(clave);
    }
    
    public HashMap<String, List<?>> getTodosLosDatos() {
        return this.datos;
    }
    
    // Validaciones
   /* public boolean validarFechas() {
        if(fechaInicio == null || fechaFin == null) {
            return false;
        }
        return !fechaInicio.isAfter(fechaFin);
    }*/
    
    @Override
    public String toString() {
        return "MReportes{" 
                + "tipoReporte=" + tipoReporte 
                + ", fechaInicio=" + fechaInicio 
                + 
                /*", fechaFin=" + fechaFin 
                + */
                ", datos=" + datos 
                + '}';
    }
}
