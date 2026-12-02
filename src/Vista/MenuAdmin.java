package Vista; //Listo

import java.awt.*;
import javax.swing.*;
import Controlador.*;
import Modelo.Cliente;
import Modelo.Transaccion;
import java.util.ArrayList;
import javax.swing.table.DefaultTableModel;

public class MenuAdmin extends BaseFrame{

    public MenuAdmin(Banco banco) {
        super("Banco — Menú Admin", banco);
        setSize(600, 400);
    }

    @Override
    public void mostrar() {
        JLabel lblTitulo = Estilo.titulo("Menu Administrador");
        super.add(lblTitulo, BorderLayout.NORTH);
        
        JPanel panelCentro = new JPanel(new GridLayout(5, 1, 8, 8));
        panelCentro.setOpaque(false);
        panelCentro.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        
        JButton btn1 = new JButton("Ranking de clientes");
        Estilo.boton(btn1);
        btn1.addActionListener(e->{
            
            String[] colummnas = {"Nombre", "Ranking"};
            DefaultTableModel modelo = new DefaultTableModel(colummnas,0){
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            for(Cliente c: banco.rankingClientes()){
                Object[] fila = {
                    c.getNombre(),c.getValorRanking()
                };
                modelo.addRow(fila);
            }
            crearTabla(modelo, banco.rankingClientes());
        });
        panelCentro.add(btn1);
        
        JButton btn2 = new JButton("Historial de Transacciones");
        Estilo.boton(btn2);
        btn2.addActionListener(e -> {
            String[] columnas = {"Fecha", "Tipo", "Monto", "Cuenta Origen", "Cuenta Destino"};
            
            DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            //  Llenar el modelo con los datos del banco           
            for (Transaccion t : banco.getHistorial()) {
                Object[] fila = {
                    t.getFecha(),
                    t.getTipo(),
                    "$" + t.getMonto(),
                    t.getCuentaOrigen(),
                    t.getCuentaDestino()
                };
                modelo.addRow(fila);
            }
            crearTabla(modelo, banco.getHistorial());
        });
        panelCentro.add(btn2);
        
        JButton btn3 = new JButton("Clientes Ordenados por nombre");
        Estilo.boton(btn3);
        btn3.addActionListener(e->{
            
            String[] columnas = {"Nombre", "Rut"};
            DefaultTableModel modelo = new DefaultTableModel(columnas, 0){
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }};
            
            for (Cliente c : banco.clientesOrdenadosPorNombre()) {
                Object[] fila = {
                    c.getNombre(),
                    c.getRut()
                };
                modelo.addRow(fila);
            };
            
            crearTabla(modelo,banco.clientesOrdenadosPorNombre());
        });
        panelCentro.add(btn3);
        
        JButton btn5 = new JButton("Salir");
        Estilo.boton(btn5);
        btn5.addActionListener(e->{
            dispose();
            new MenuPrincipal(banco).mostrar();
        });
        panelCentro.add(btn5);
        
        super.add(panelCentro, BorderLayout.CENTER);
        
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    public void crearTabla(DefaultTableModel modelo, ArrayList lista){
            JTable tabla = new JTable(modelo);
            Estilo.tabla(tabla);
            JScrollPane scrollPane = new JScrollPane(tabla);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());

            //  Mostrar en una ventana emergente 
            JDialog dialogTabla = new JDialog(this, "Historial de Transacciones", true);
            dialogTabla.setSize(650, 350);
            dialogTabla.setLocationRelativeTo(this);
            dialogTabla.getContentPane().setBackground(Estilo.FONDO);
            dialogTabla.add(scrollPane, BorderLayout.CENTER);
            
            JPanel botones = new JPanel(new GridLayout(3,0, 8, 8));
            botones.setOpaque(false);
            botones.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            
            Object item = lista.get(0);
            if (item instanceof Cliente){
                JButton btnEliminar = new JButton("Eliminar");
                Estilo.boton(btnEliminar);
                btnEliminar.addActionListener((var e) -> {
                int fila = tabla.getSelectedRow();
                
                if (fila == -1) {
                    JOptionPane.showMessageDialog(this,"Seleccione para eliminar");
                    return;
                }
                // Confirmar antes de eliminar
                int resp = JOptionPane.showConfirmDialog(this,"¿Confirmar eliminacion? "+ JOptionPane.YES_NO_OPTION);
                if (resp == JOptionPane.YES_OPTION) {
                    
                    boolean eliminadoBackend = false;
                    
                    if (item instanceof Cliente cliente) {
                        eliminadoBackend = banco.eliminarCliente(cliente);
                    }
                    if (eliminadoBackend) {
                        lista.remove(fila);
                        modelo.removeRow(fila);
                    } else {
                        JOptionPane.showMessageDialog(dialogTabla, "No se pudo eliminar del sistema.");
                    }
                }
            dialogTabla.setVisible(true);
            });
            
            
            botones.add(btnEliminar);
            }
            
            JButton btnInforme = new JButton("Generar informe");
            Estilo.boton(btnInforme);
            btnInforme.addActionListener(l ->{
                
                
                }
            );
            botones.add(btnInforme);
            
            JButton btnCerrar = new JButton("Cerrar");
            Estilo.boton(btnCerrar);
            btnCerrar.addActionListener(ev -> dialogTabla.dispose());
            botones.add(btnCerrar);
            
            dialogTabla.add(botones, BorderLayout.SOUTH);
            
            dialogTabla.setVisible(true);
    }
}
