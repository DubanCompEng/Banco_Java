package Vista; //Listo


import Controlador.Banco;
import java.awt.BorderLayout;
import java.awt.*;
import javax.swing.*;

public class LoginVista extends BaseFrame {
    
    public LoginVista(Banco banco) {
        super("Banco — Login", banco);
        setSize(450, 350);
        setResizable(false);
    }

    @Override
    public void mostrar(){
        JLabel lblTitulo = Estilo.titulo("Login");
        super.add(lblTitulo, BorderLayout.NORTH);
        
        JPanel formulario = new JPanel(new GridLayout(2,2,8,8));
        formulario.setOpaque(false);
        formulario.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        
        JLabel lblRut = new JLabel("Rut");
        lblRut.setFont(Estilo.FUENTE_TEXTO);
        lblRut.setForeground(Estilo.TEXTO);
        JTextField txtRut = new JTextField();
        Estilo.campo(txtRut);
        formulario.add(lblRut);
        formulario.add(txtRut);
        
        JLabel lblClave = new JLabel("Clave");
        lblClave.setFont(Estilo.FUENTE_TEXTO);
        lblClave.setForeground(Estilo.TEXTO);
        JTextField txtClave = new JPasswordField();
        Estilo.campo(txtClave);
        formulario.add(lblClave);
        formulario.add(txtClave);
        
        JPanel botones = new JPanel(new GridLayout(3, 1));
        botones.setOpaque(false);
        botones.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        
        JLabel lblText = new JLabel(" ");
        lblText.setHorizontalAlignment(SwingConstants.CENTER);
        lblText.setFont(Estilo.FUENTE_TEXTO);
        lblText.setForeground(Estilo.TEXTO);
        lblText.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        
        JButton btn1 = new JButton("Iniciar sesion");
        Estilo.boton(btn1);
        btn1.addActionListener(e -> {
            if (banco.autenticar(txtRut.getText(), txtClave.getText()) != null){
                dispose();
                new MenuCliente(banco, banco.autenticar(txtRut.getText(), txtClave.getText())).mostrar();
            }else{
                lblText.setText("Las credenciales no coinciden.");
            }
        });
        
        JButton btn5 = new JButton("Volver");
        Estilo.boton(btn5);
        btn5.addActionListener(e->{
            dispose();
            new MenuPrincipal(banco).mostrar();
        });
        
        botones.add(lblText);
        botones.add(btn1);
        botones.add(btn5);
        super.add(formulario, BorderLayout.CENTER);
        super.add(botones, BorderLayout.SOUTH);
        
        setLocationRelativeTo(null);
        setVisible(true);}
}