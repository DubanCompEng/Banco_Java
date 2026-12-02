package Vista; //Listo

import Controlador.Banco;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class MenuPrincipal extends BaseFrame {
    public MenuPrincipal(Banco banco) {
        super("Banco — Menú", banco);
        setSize(600, 400);
    }
    
    @Override
    public void mostrar() {
        JLabel lblTitulo = Estilo.titulo("Menu Principal");
        super.add(lblTitulo, BorderLayout.NORTH);
        
        JPanel botones = new JPanel(new GridLayout(3,0, 8, 8));
        botones.setOpaque(false);
        botones.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        
        JButton btn1 = new JButton("Iniciar sesion");
        Estilo.boton(btn1);
        btn1.addActionListener(e -> {
            dispose();
            new LoginVista(banco).mostrar();
        });
        botones.add(btn1);
        
        JButton btn2 = new JButton("Registrar cliente");
        Estilo.boton(btn2);
        btn2.addActionListener(e -> {
            dispose();
            new MenuRegistrar(banco).mostrar();
        });
        botones.add(btn2);
        
        JButton btn3 = new JButton("Iniciar administrador");
        Estilo.boton(btn3);
        btn3.addActionListener(new ActionListener() {
            
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane frame = new JOptionPane();
                String clave = JOptionPane.showInputDialog(frame, "Ingrese la contraseña de administrador:");
                if (clave != null && clave.equals(banco.CLAVE_ADMIN)){
                    dispose();
                    new MenuAdmin(banco).mostrar();
                } else {
                    JOptionPane.showMessageDialog(frame,"Clave incorrecta.","Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        botones.add(btn3, BorderLayout.SOUTH);
        
        super.add(botones);
        
        setLocationRelativeTo(null);
        setVisible(true);
    }
}