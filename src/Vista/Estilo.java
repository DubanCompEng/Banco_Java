package Vista;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.*;

    
public class Estilo {
    public static final Color FONDO = new Color(245, 247, 250);
    public static final Color TITULO = new Color(30, 60, 114);
    public static final Color TEXTO = new Color(55, 65, 81);
    public static final Color BORDE = new Color(214, 220, 230);
    public static final Color BOTON = Color.WHITE;
    public static final Color BOTON_HOVER = new Color(235, 240, 248);

    public static final Font FUENTE_TITULO = new Font("Serif", Font.BOLD, 24);
    public static final Font FUENTE_TEXTO = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FUENTE_BOTON = new Font("SansSerif", Font.PLAIN, 14);

    // titulo de cada menu 
    public static JLabel titulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(FUENTE_TITULO);
        label.setForeground(TITULO);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(18, 12, 12, 12));
        return label;
    }

    // diseño de botones
    public static void boton(JButton boton) {
        boton.setFont(FUENTE_BOTON);
        boton.setForeground(TEXTO);
        boton.setBackground(BOTON);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));

        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                boton.setBackground(BOTON_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boton.setBackground(BOTON);
            }
        });
    }

    // diseño de campos de texto
    public static void campo(JTextField campo) {
        campo.setFont(FUENTE_TEXTO);
        campo.setForeground(TEXTO);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    // diseño de tablas
    public static void tabla(JTable tabla) {
        tabla.setFont(FUENTE_TEXTO);
        tabla.setForeground(TEXTO);
        tabla.setRowHeight(26);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = tabla.getTableHeader();
        header.setFont(FUENTE_BOTON.deriveFont(Font.BOLD));
        header.setBackground(FONDO);
        header.setForeground(TITULO);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE));
    }
}
