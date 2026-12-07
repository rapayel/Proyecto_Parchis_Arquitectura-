package org.presentacion.mvc;

import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public final class PanelSeleccionPerfil extends JPanel {
    private final JTextField nombre = new JTextField(16);
    private final JComboBox<Integer> avatar;
    private final JComboBox<String> color;

    public PanelSeleccionPerfil() {
        super(new GridLayout(3, 2, 8, 8));
        Integer[] avatares = new Integer[AvataresCompartidos.cantidad()];
        String[] colores = new String[ColoresPerfil.cantidad()];
        for (int i = 0; i < avatares.length; i++) {
            avatares[i] = i + 1;
        }
        for (int i = 0; i < colores.length; i++) {
            colores[i] = ColoresPerfil.nombre(i + 1);
        }
        avatar = new JComboBox<>(avatares);
        color = new JComboBox<>(colores);
        avatar.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    javax.swing.JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(AvataresCompartidos.nombre((Integer) value));
                return this;
            }
        });
        avatar.setSelectedIndex((int) (Math.random() * avatares.length));
        color.setSelectedIndex((int) (Math.random() * ColoresPerfil.cantidad()));
        add(new JLabel("Nombre:"));
        add(nombre);
        add(new JLabel("Avatar:"));
        add(avatar);
        add(new JLabel("Color de fichas:"));
        add(color);
    }

    public PerfilJugador obtenerPerfil() {
        return new PerfilJugador(
                nombre.getText(),
                (Integer) avatar.getSelectedItem(),
                color.getSelectedIndex() + 1);
    }
}
