package Vista;  //Listo


import Controlador.Banco;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class MenuRegistrar extends BaseFrame {

    public MenuRegistrar(Banco banco)  {
        super("Banco — Registrar", banco);
        setSize(400, 300);
        setResizable(false);
    }

    @Override
    public void mostrar() {
        JLabel lblTitulo = Estilo.titulo("Registrar nuevo cliente");
        super.add(lblTitulo, BorderLayout.NORTH);
        
        
        JPanel formulario = new JPanel(new GridLayout(3, 2, 8, 8));
        formulario.setOpaque(false);
        formulario.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel lblRut = new JLabel("Rut:");
        lblRut.setHorizontalAlignment(SwingConstants.CENTER);
        lblRut.setFont(Estilo.FUENTE_TEXTO);
        lblRut.setForeground(Estilo.TEXTO);
        JTextField txtRut = new JTextField();
        Estilo.campo(txtRut);
        formulario.add(lblRut);
        formulario.add(txtRut);
        
        JLabel lblNombre = new JLabel("Nombre:");
        lblNombre.setHorizontalAlignment(SwingConstants.CENTER);
        lblNombre.setFont(Estilo.FUENTE_TEXTO);
        lblNombre.setForeground(Estilo.TEXTO);
        JTextField txtNombre = new JTextField();
        Estilo.campo(txtNombre);
        formulario.add(lblNombre);
        formulario.add(txtNombre);
        
        JLabel lblClave = new JLabel("Clave:");
        lblClave.setHorizontalAlignment(SwingConstants.CENTER);
        lblClave.setFont(Estilo.FUENTE_TEXTO);
        lblClave.setForeground(Estilo.TEXTO);
        JTextField txtClave = new JTextField();
        Estilo.campo(txtClave);
        formulario.add(lblClave);
        formulario.add(txtClave);
        
        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(formulario, BorderLayout.NORTH);
        super.add(centro, BorderLayout.CENTER);
        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotones.setOpaque(false);
        
        JLabel lblMensaje = new JLabel("");
        lblMensaje.setHorizontalAlignment(SwingConstants.RIGHT);
        lblMensaje.setForeground(Estilo.TEXTO);
        panelBotones.add(lblMensaje);

        JButton btnRegistrar = new JButton("Registrar");
        Estilo.boton(btnRegistrar);
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String rut = txtRut.getText().trim();
                String nombre = txtNombre.getText().trim();
                String clave = txtClave.getText().trim();
                if (rut.isEmpty() || nombre.isEmpty() || clave.isEmpty()) {
                    lblMensaje.setText("Completa todos los campos.");
                    return;
                }

                if (banco.buscarCliente(rut) != null) {
                    lblMensaje.setText("Ese RUT ya está registrado.");
                    return;
                }

                JOptionPane frame = new JOptionPane();
                int r = JOptionPane.showConfirmDialog(frame, "¿Confirmar registro del cliente?","Confirmar",JOptionPane.YES_NO_OPTION);
                if (r != JOptionPane.YES_OPTION) {
                    return;
                }

                banco.registrarCliente(nombre, rut, clave);
                banco.guardarDatos();
                lblMensaje.setText("Usuario registrado con éxito.");

                JOptionPane.showMessageDialog(frame,
                        "Cliente registrado correctamente.\nYa puedes iniciar sesión.",
                        "Registro exitoso",
                        JOptionPane.INFORMATION_MESSAGE);

                dispose();
                new LoginVista(banco).mostrar();
            }
        });panelBotones.add(btnRegistrar);
        
        JButton btnSalir = new JButton("Salir");
        Estilo.boton(btnSalir);
        btnSalir.setHorizontalAlignment(SwingConstants.RIGHT);
        btnSalir.addActionListener(e ->{
            dispose();
            new MenuPrincipal(banco).mostrar();
        });
        panelBotones.add(btnSalir);
        super.add(panelBotones, BorderLayout.SOUTH);
        
        setLocationRelativeTo(null);
        setVisible(true);
    }
}
