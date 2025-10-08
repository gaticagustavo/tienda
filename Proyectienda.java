package proyectienda;

import Controlador.ControlMenu;
import Controlador.ControlVentas;
import Controlador.ControlEnviosD;
import Controlador.ControlProveedor;
import Controlador.ControlReportes;
import Modelo.MProveedor;
import Modelo.MReportes;
import Vistas.EnviosD;
import Vistas.MenuPrincipal;
import Vistas.Producto;
import Vistas.Ventas;
import Vistas.Proveedores;
import Vistas.Reportes; 
import controlador.ControlProducto;
import java.time.LocalDate;
import modelo.Consultas;
import modelo.Mproducto;
import modelo.MEnviosD;
import javax.swing.SwingUtilities;

public class Proyectienda {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Inicializar modelos y vistas
            Mproducto modeloProducto = new Mproducto();
            Consultas consultas = new Consultas();
            MEnviosD modeloEnviosD = new MEnviosD();
            MProveedor modeloProveedor = new MProveedor();
            MReportes modeloReportes = new MReportes(); 

            MenuPrincipal vistaMenu = new MenuPrincipal();
            Producto vistaProducto = new Producto();
            Ventas vistaVentas = new Ventas();
            EnviosD vistaEnviosD = new EnviosD();
            Proveedores vistaProveedor = new Proveedores();
            Reportes vistaReportes = new Reportes(); 

            // Inicializar controladores
            ControlProducto controlProducto = new ControlProducto(modeloProducto, consultas, vistaProducto, vistaMenu);
            ControlVentas controlVentas = new ControlVentas(vistaVentas, vistaMenu, consultas);
            ControlEnviosD controlEnviosD = new ControlEnviosD(modeloEnviosD, consultas, vistaEnviosD, vistaMenu);
            ControlProveedor controlProveedor = new ControlProveedor(modeloProveedor, consultas, vistaProveedor, vistaMenu);
            ControlReportes controlReportes = new ControlReportes(vistaReportes, vistaMenu, consultas); 

            ControlMenu controlMenu = new ControlMenu(vistaMenu, controlProducto, controlVentas, controlEnviosD, controlProveedor, controlReportes); 

            // Iniciar y mostrar el menú principal
            vistaMenu.setVisible(true);
        });
    }
}

