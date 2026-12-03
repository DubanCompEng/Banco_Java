package Vista;


import Controlador.Banco;
import Modelo.*;
import java.awt.*;
import Modelo.Cuentas.*;
import Modelo.enums.*;
import Modelo.excepciones.*;
import java.text.NumberFormat;  //Libreria para la moneda
import java.time.format.DateTimeFormatter; // libreria para el formato de fecha
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MenuCliente extends BaseFrame {

    private static final NumberFormat MONEDA = NumberFormat.getNumberInstance(Locale.of("es", "CL"));
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Cliente cliente;

    public MenuCliente(Banco banco, Cliente cliente) {
        super("Banco — Cliente", banco);
        this.cliente = cliente;
        setSize(400, 300);
        setResizable(false);
    }

    @Override
    public void mostrar() {
        
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setOpaque(false);
        
        JLabel lblTitulo = Estilo.titulo("Menu Cliente");
        panelSuperior.add(lblTitulo, BorderLayout.CENTER);

        
        JButton btnSalir = new JButton("Salir");
        Estilo.boton(btnSalir);
        btnSalir.setHorizontalAlignment(SwingConstants.RIGHT);
        btnSalir.addActionListener(e ->{
            dispose();
            new MenuPrincipal(banco).mostrar();
        });
        panelSuperior.add(btnSalir, BorderLayout.WEST);
        
        super.add(panelSuperior, BorderLayout.NORTH);
        
        JPanel botones = new JPanel(new GridLayout(6,0, 8, 8));
        botones.setOpaque(false);
        botones.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        
        JButton btn1 = new JButton("Ver Perfil");
        Estilo.boton(btn1);
        btn1.addActionListener(e -> verPerfil());
        botones.add(btn1);
        
        JButton btn2 = new JButton("Administrar cuentas");
        Estilo.boton(btn2);
        btn2.addActionListener(e -> administrarCuentas());
        botones.add(btn2);
        
        JButton btn3 = new JButton("Realizar transaccion");
        Estilo.boton(btn3);
        btn3.addActionListener(e -> realizarTransferencia());
        botones.add(btn3);
        
        JButton btn4 = new JButton("Realizar retiro");
        Estilo.boton(btn4);
        btn4.addActionListener(e -> realizarRetiro());
        botones.add(btn4);
    
        JButton btn5 = new JButton("Depositar");
        Estilo.boton(btn5);
        btn5.addActionListener(e -> depositar());
        botones.add(btn5);
        
        super.add(botones, BorderLayout.CENTER);
        
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ---------Perfil
    private void verPerfil() {
        JDialog dialogo = new JDialog(this, "Mi perfil", true);

        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBackground(Estilo.FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel datos = new JPanel(new GridLayout(0, 2, 8, 6));
        datos.setOpaque(false);
        datos.add(new JLabel("Nombre:"));
        datos.add(new JLabel(cliente.getNombre()));
        datos.add(new JLabel("RUT:"));
        datos.add(new JLabel(cliente.getRut()));
        datos.add(new JLabel("Cuentas:"));
        datos.add(new JLabel(String.valueOf(cliente.getCuentas().size())));
        datos.add(new JLabel("Saldo total:"));
        datos.add(new JLabel(formatoMonto(cliente.getValorRanking())));
        datos.add(new JLabel("Conocidos:"));
        datos.add(new JLabel(cliente.getConocidos().isEmpty()
                ? "—"
                : String.join(", ", cliente.getConocidos())));
        contenido.add(datos, BorderLayout.NORTH);

        DefaultTableModel modelo = crearModelo(new String[]{"Tipo", "Número", "Saldo"});
        cargarCuentas(modelo, cliente.getCuentas());
        JTable tabla = new JTable(modelo);
        Estilo.tabla(tabla);
        contenido.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JButton cerrar = new JButton("Cerrar");
        Estilo.boton(cerrar);
        cerrar.addActionListener(e -> dialogo.dispose());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.add(cerrar);
        contenido.add(pie, BorderLayout.SOUTH);

        dialogo.setContentPane(contenido);
        dialogo.setSize(520, 360);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    //-------------- Administración de cuentas
    private void administrarCuentas() {
        JDialog dialogo = new JDialog(this, "Administrar cuentas", true);

        DefaultTableModel modelo = crearModelo(new String[]{"Tipo", "Número", "Saldo"});
        JTable tabla = new JTable(modelo);
        Estilo.tabla(tabla);
        cargarCuentas(modelo, cliente.getCuentas());

        JButton crear = new JButton("Crear cuenta");
        Estilo.boton(crear);
        crear.addActionListener(e -> {
            TipoCuenta tipo = (TipoCuenta) JOptionPane.showInputDialog(
                    dialogo,
                    "Selecciona el tipo de cuenta:",
                    "Crear cuenta",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    TipoCuenta.values(),
                    TipoCuenta.VISTA);
            if (tipo == null) {
                return;
            }

            boolean creada = banco.crearCuenta(cliente, tipo);
            if (!creada) {
                JOptionPane.showMessageDialog(
                        dialogo,
                        "No se pudo crear la cuenta corriente.\n"
                        + "Se requiere un saldo total mínimo de $100.000.",
                        "Cuenta rechazada",
                        JOptionPane.WARNING_MESSAGE);
            }
            cargarCuentas(modelo, cliente.getCuentas());
        });

        JButton eliminar = new JButton("Eliminar cuenta");
        Estilo.boton(eliminar);
        eliminar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(dialogo,
                        "Selecciona una cuenta para eliminar.",
                        "Sin selección",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Cuenta cuenta = cliente.getCuentas().get(fila);
            int respuesta = JOptionPane.showConfirmDialog(
                    dialogo,
                    "¿Eliminar la cuenta " + cuenta.getNumeroCuenta() + "?",
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }

            boolean eliminada = banco.eliminarCuenta(cliente, cuenta);
            if (!eliminada) {
                JOptionPane.showMessageDialog(
                        dialogo,
                        "No se puede eliminar una cuenta con deuda activa.",
                        "Cuenta no eliminada",
                        JOptionPane.WARNING_MESSAGE);
            }
            cargarCuentas(modelo, cliente.getCuentas());
        });

        JButton historial = new JButton("Ver historial");
        Estilo.boton(historial);
        historial.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(dialogo,
                        "Selecciona una cuenta para ver su historial.",
                        "Sin selección",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            mostrarHistorial(dialogo, cliente.getCuentas().get(fila));
        });

        JButton cerrar = new JButton("Cerrar");
        Estilo.boton(cerrar);
        cerrar.addActionListener(e -> dialogo.dispose());

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(crear);
        acciones.add(eliminar);
        acciones.add(historial);
        acciones.add(cerrar);

        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBackground(Estilo.FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        contenido.add(new JScrollPane(tabla), BorderLayout.CENTER);
        contenido.add(acciones, BorderLayout.SOUTH);

        dialogo.setContentPane(contenido);
        dialogo.setSize(640, 380);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    // --------------Transferencia
    private void realizarTransferencia() {
        if (cliente.getCuentas().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No tienes cuentas para realizar una transferencia.",
                    "Transferencia",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Cuenta origen = seleccionarCuenta(this, "Cuenta de origen:", cliente.getCuentas());
        if (origen == null) {
            return;
        }

        String mensaje = "RUT del destinatario:";
        if (!cliente.getConocidos().isEmpty()) {
            mensaje += "\nConocidos: " + String.join(", ", cliente.getConocidos());
        }
        String rut = JOptionPane.showInputDialog(this, mensaje, "Transferencia",
                JOptionPane.QUESTION_MESSAGE);
        if (rut == null) {
            return;
        }
        rut = rut.trim();
        if (rut.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debes ingresar un RUT.",
                    "Transferencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Cliente destinoCliente = banco.buscarCliente(rut);
        if (destinoCliente == null) {
            JOptionPane.showMessageDialog(this,
                    "No existe un cliente con el RUT ingresado.",
                    "Transferencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (destinoCliente.getCuentas().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "El cliente destino no tiene cuentas.",
                    "Transferencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Cuenta destino = seleccionarCuenta(this,
                "Cuenta de destino de " + destinoCliente.getNombre() + ":",
                destinoCliente.getCuentas());
        if (destino == null) {
            return;
        }
        if (origen == destino) {
            JOptionPane.showMessageDialog(this,
                    "La cuenta de origen y destino no pueden ser la misma.",
                    "Transferencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Double monto = pedirMonto(this,
                "Monto a transferir:\nOrigen: " + origen.mostrarInfo());
        if (monto == null) {
            return;
        }

        try {
            banco.realizarTransaccion(origen, destino, TipoTransaccion.TRANSFERENCIA, monto);
            if (!rut.equals(cliente.getRut()) && !cliente.getConocidos().contains(rut)) {
                cliente.agregarConocido(rut);
            }
            JOptionPane.showMessageDialog(this,
                    "Transferencia realizada correctamente.\n\n"
                    + "Origen: " + origen.getNumeroCuenta() + "\n"
                    + "Destino: " + destino.getNumeroCuenta() + "\n"
                    + "Monto: " + formatoMonto(monto) + "\n"
                    + "Nuevo saldo origen: " + formatoMonto(origen.getSaldo()),
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (MontoInvalidoException | SaldoInsuficienteException | MaxRetirosException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Transferencia rechazada", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------Retiro
    private void realizarRetiro() {
        if (cliente.getCuentas().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No tienes cuentas para realizar un retiro.",
                    "Retiro", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Cuenta cuenta = seleccionarCuenta(this, "Cuenta de origen del retiro:",
                cliente.getCuentas());
        if (cuenta == null) {
            return;
        }

        Double monto = pedirMonto(this,
                "Monto a retirar de la cuenta " + cuenta.getNumeroCuenta() + ":");
        if (monto == null) {
            return;
        }

        try {
            banco.realizarTransaccion(cuenta, null, TipoTransaccion.RETIRO, monto);
            JOptionPane.showMessageDialog(this,
                    "Retiro realizado correctamente.\n\n"
                    + "Cuenta: " + cuenta.getNumeroCuenta() + "\n"
                    + "Monto: " + formatoMonto(monto) + "\n"
                    + "Nuevo saldo: " + formatoMonto(cuenta.getSaldo()),
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (MontoInvalidoException | SaldoInsuficienteException | MaxRetirosException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Retiro rechazado", JOptionPane.ERROR_MESSAGE);
        }
    }

    //-------------- Depósito
    private void depositar() {
        if (cliente.getCuentas().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No tienes cuentas para realizar un depósito.",
                    "Depósito", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Cuenta cuenta = seleccionarCuenta(this, "Cuenta de destino del depósito:",
                cliente.getCuentas());
        if (cuenta == null) {
            return;
        }

        Double monto = pedirMonto(this,
                "Monto a depositar en la cuenta " + cuenta.getNumeroCuenta() + ":");
        if (monto == null) {
            return;
        }

        try {
            banco.realizarTransaccion(null, cuenta, TipoTransaccion.DEPOSITO, monto);
            JOptionPane.showMessageDialog(this,
                    "Depósito realizado correctamente.\n\n"
                    + "Cuenta: " + cuenta.getNumeroCuenta() + "\n"
                    + "Monto: " + formatoMonto(monto) + "\n"
                    + "Nuevo saldo: " + formatoMonto(cuenta.getSaldo()),
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (MontoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Depósito rechazado", JOptionPane.ERROR_MESSAGE);
        }
    }

    // -------------Historial de una cuenta
    private void mostrarHistorial(Component padre, Cuenta cuenta) {
        ArrayList<Transaccion> movimientos = cuenta.getHistorial();
        if (movimientos.isEmpty()) {
            JOptionPane.showMessageDialog(padre,
                    "La cuenta no tiene movimientos registrados.",
                    "Historial", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        DefaultTableModel modelo = crearModelo(
                new String[]{"Fecha", "Tipo", "Monto", "Origen", "Destino"});
        for (Transaccion t : movimientos) {
            modelo.addRow(new Object[]{
                t.getFecha().format(FORMATO_FECHA),
                t.getTipo(),
                formatoMonto(t.getMonto()),
                t.getCuentaOrigen(),
                t.getCuentaDestino()
            });
        }

        JTable tabla = new JTable(modelo);
        Estilo.tabla(tabla);
        JDialog dialogo = new JDialog(this,
                "Historial de la cuenta " + cuenta.getNumeroCuenta(), true);

        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBackground(Estilo.FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        contenido.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JButton btnDescargar = new JButton("Descargar cartola");
        Estilo.boton(btnDescargar);
        btnDescargar.addActionListener(e -> {banco.descargarPDF(tabla, "Cartola");});
        JButton cerrar = new JButton("Cerrar");
        Estilo.boton(cerrar);
        cerrar.addActionListener(e -> dialogo.dispose());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.add(btnDescargar);
        pie.add(cerrar);
        contenido.add(pie, BorderLayout.SOUTH);

        dialogo.setContentPane(contenido);
        dialogo.setSize(700, 360);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    //--- Otros 
    private DefaultTableModel crearModelo(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void cargarCuentas(DefaultTableModel modelo, List<Cuenta> cuentas) {
        modelo.setRowCount(0);
        for (Cuenta cuenta : cuentas) {
            modelo.addRow(new Object[]{
                tipoCuenta(cuenta),
                cuenta.getNumeroCuenta(),
                formatoMonto(cuenta.getSaldo())
            });
        }
    }

    private String tipoCuenta(Cuenta cuenta) {
        if (cuenta instanceof CuentaVista) {
            return "Vista";
        }
        if (cuenta instanceof CuentaAhorro) {
            return "Ahorro";
        }
        if (cuenta instanceof CuentaCorriente) {
            return "Corriente";
        }
        return "Cuenta";
    }

    private Cuenta seleccionarCuenta(Component padre, String mensaje, List<Cuenta> cuentas) {
        if (cuentas == null || cuentas.isEmpty()) {
            return null;
        }

        String[] opciones = new String[cuentas.size()];
        for (int i = 0; i < cuentas.size(); i++) {
            opciones[i] = cuentas.get(i).mostrarInfo();
        }

        Object seleccion = JOptionPane.showInputDialog(
                padre,
                mensaje,
                "Seleccionar cuenta",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]);
        if (seleccion == null) {
            return null;
        }

        for (int i = 0; i < opciones.length; i++) {
            if (opciones[i].equals(seleccion)) {
                return cuentas.get(i);
            }
        }
        return null;
    }

    private Double pedirMonto(Component padre, String mensaje) {
        while (true) {
            String entrada = JOptionPane.showInputDialog(
                    padre,
                    mensaje + "\nEjemplo: 15000 o 15000,50",
                    "Monto",
                    JOptionPane.QUESTION_MESSAGE);
            if (entrada == null) {
                return null;
            }

            try {
                double monto = Double.parseDouble(entrada.trim().replace(',', '.'));
                if (monto > 0) {
                    return monto;
                }
            } catch (NumberFormatException ignored) {
            }

            JOptionPane.showMessageDialog(padre,
                    "Ingresa un monto numérico mayor a 0.",
                    "Monto inválido",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String formatoMonto(double monto) {
        String valor = MONEDA.format(Math.abs(monto));
        return (monto < 0 ? "-$" : "$") + valor;
    }
}
