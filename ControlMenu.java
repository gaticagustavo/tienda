package Controlador;

import Vistas.MenuPrincipal;
import controlador.ControlProducto;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ControlMenu implements ActionListener {
    private MenuPrincipal menuPrincipal;
    private ControlProducto controlProducto;
    private ControlVentas controlVentas;
    private ControlEnviosD controlEnviosD;
    private ControlProveedor controlProveedor; 
    private ControlReportes controlReportes;
    
    public ControlMenu(MenuPrincipal menuPrincipal, 
                       ControlProducto controlProducto, 
                       ControlVentas controlVentas, 
                       ControlEnviosD controlEnviosD, 
                       ControlProveedor controlProveedor,
                       ControlReportes controlReportes) {
        
        this.menuPrincipal = menuPrincipal;
        this.controlProducto = controlProducto;
        this.controlVentas = controlVentas;
        this.controlEnviosD = controlEnviosD;
        this.controlProveedor = controlProveedor;
        this.controlReportes = controlReportes;

        // Asignar action listeners a los botones del menú principal
        this.menuPrincipal.getjBproducto().addActionListener(this);
        this.menuPrincipal.getBtnVentas().addActionListener(this);
        this.menuPrincipal.getBtnenviosDomi().addActionListener(this);
        this.menuPrincipal.getBtnproveedor().addActionListener(this);
        this.menuPrincipal.getBtnSalir().addActionListener(this);
        this.menuPrincipal.getBtnReportes().addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == menuPrincipal.getjBproducto()) {
            menuPrincipal.setVisible(false);
            
            controlProducto.iniciar();
        } else if (e.getSource() == menuPrincipal.getBtnVentas()) {
            menuPrincipal.setVisible(false);
            controlVentas.iniciar();
        } else if (e.getSource() == menuPrincipal.getBtnenviosDomi()) {
            menuPrincipal.setVisible(false);
            controlEnviosD.iniciar();
        } else if (e.getSource() == menuPrincipal.getBtnproveedor()) {
            menuPrincipal.setVisible(false);
            controlProveedor.iniciar(); 
        }else if(e.getSource() == menuPrincipal.getBtnReportes()){
         menuPrincipal.setVisible(false);
            controlReportes.iniciar(); 
      }  else if (e.getSource() == menuPrincipal.getBtnSalir()) {
            System.exit(0);
        }
    }
}
