/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package vistas;

import controlador.ControladorConfiguracion;
import entidades.Color;
import interfaces.IObservador;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import modelos.ColoresJuego;

/**
 *
 * @author Edgar Urias
 */
public class frmConfigColores extends javax.swing.JFrame implements IObservador {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(frmConfigColores.class.getName());

    private ControladorConfiguracion controlador;
    private int posicionSeleccionada;
    private javax.swing.JButton btnGuardarColores;

    /**
     * Creates new form frmConfigColores
     */
    public frmConfigColores() {
        this(null);
    }

    public frmConfigColores(ControladorConfiguracion controlador) {
        this.controlador = controlador;
        initComponents();
        construirInterfaz();

        if (controlador != null) {
            controlador.agregarObservador(this);
            cargarCatalogoColores(controlador.obtenerCatalogoColores());
            mostrarColoresJuego(controlador.getColoresJuego());
        }

        setSize(900, 600);
        setLocationRelativeTo(null);
    }

    //construye la interfaz
    private void construirInterfaz() {
        java.awt.Container raiz = getContentPane();
        raiz.removeAll();
        raiz.setLayout(new BorderLayout());

        JPanel fondo = EstiloInterfaz.panelConFondo();
        raiz.add(fondo, BorderLayout.CENTER);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(EstiloInterfaz.AZUL);
        cabecera.setPreferredSize(new Dimension(0, 100));
        JLabel titulo = EstiloInterfaz.titulo("Selección de color", 42);
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 0));
        cabecera.add(titulo, BorderLayout.CENTER);
        fondo.add(cabecera, BorderLayout.NORTH);

        JPanel contenido = new JPanel(new GridBagLayout());
        contenido.setOpaque(false);
        contenido.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.gridx = 0;
        gbc.gridy = 0;
        contenido.add(crearPanelJugadores(), gbc);
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 40, 0, 0);
        contenido.add(crearPanelCatalogo(), gbc);
        fondo.add(contenido, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.setBorder(BorderFactory.createEmptyBorder(0, 40, 24, 40));
        JButton btnCancelar = EstiloInterfaz.botonRedondeado("Cancelar", EstiloInterfaz.ROJO, 140, 44);
        btnCancelar.addActionListener(evt -> dispose());
        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        izquierda.setOpaque(false);
        izquierda.add(btnCancelar);
        btnGuardarColores = EstiloInterfaz.botonRedondeado("Guardar colores", EstiloInterfaz.VERDE, 180, 44);
        btnGuardarColores.addActionListener(evt -> {
            if (controlador != null) {
                controlador.guardarColoresJuego();
            }
            dispose();
        });
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        derecha.setOpaque(false);
        derecha.add(btnGuardarColores);
        pie.add(izquierda, BorderLayout.WEST);
        pie.add(derecha, BorderLayout.EAST);
        fondo.add(pie, BorderLayout.SOUTH);
    }

    private JPanel crearPanelJugadores() {
        //panel con fodo azul
        pnlColoresJuego.removeAll();
        pnlColoresJuego.setLayout(new GridLayout(4, 1, 0, 10));
        pnlColoresJuego.setBackground(EstiloInterfaz.AZUL);
        pnlColoresJuego.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        pnlColoresJuego.setPreferredSize(new Dimension(300, 400));
        return pnlColoresJuego;
    }

    private JPanel crearPanelCatalogo() {
        pnlCatalogoColores.removeAll();
        pnlCatalogoColores.setLayout(new GridLayout(4, 4, 8, 8));
        pnlCatalogoColores.setBackground(EstiloInterfaz.AZUL);
        pnlCatalogoColores.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        pnlCatalogoColores.setPreferredSize(new Dimension(380, 380));
        return pnlCatalogoColores;
    }

    //cargar los 16 colores del CatalogoJuego
    public void cargarCatalogoColores(List<Color> colores) {
        pnlCatalogoColores.removeAll();
        if (colores != null) {
            for (Color color : colores) {
                JButton btn = crearBotonColor(color, 62, false);
                btn.setToolTipText("Color " + color.getIdColor() + "  #" + color.getCodHex());
                btn.addActionListener(evt -> cambiaColores(posicionSeleccionada, color));
                pnlCatalogoColores.add(btn);
            }
        }
        pnlCatalogoColores.revalidate();
        pnlCatalogoColores.repaint();
    }

    //los 4 colores del juego
    public void mostrarColoresJuego(ColoresJuego coloresJuego) {
        pnlColoresJuego.removeAll();
        if (coloresJuego != null) {
            List<Color> colores = coloresJuego.getColores();
            for (int i = 0; i < colores.size(); i++) {
                Color color = colores.get(i);
                final int pos = i;
                JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
                fila.setOpaque(false);
                JButton btn = crearBotonColor(color, 60, pos == posicionSeleccionada);
                btn.setToolTipText("Seleccionar Jugador " + (pos + 1));
                btn.addActionListener(evt -> {
                    posicionSeleccionada = pos;
                    mostrarColoresJuego(coloresJuego);
                });
                fila.add(btn);
                fila.add(EstiloInterfaz.etiqueta("Jugador " + (pos + 1), 20, false));
                pnlColoresJuego.add(fila);
            }
        }
        pnlColoresJuego.revalidate();
        pnlColoresJuego.repaint();
    }

    public void cambiaColores(int id, Color nuevoColor) {
        if (controlador != null) {
            controlador.cambiarColores(id, nuevoColor);
        }
    }

    public void mostrarMensaje(String mensaje) {
        javax.swing.JOptionPane.showMessageDialog(this, mensaje);
    }

    @Override
    public void actualizar() {
        if (controlador != null) {
            mostrarColoresJuego(controlador.getColoresJuego());
        }
    }

    private JButton crearBotonColor(Color color, int lado, boolean seleccionado) {
        return EstiloInterfaz.cuadradoColor(
                new java.awt.Color(Integer.parseInt(color.getCodHex(), 16)), lado, seleccionado);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlCatalogoColores = new javax.swing.JPanel();
        pnlColoresJuego = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pnlCatalogoColores.setBackground(new java.awt.Color(4, 10, 45));

        javax.swing.GroupLayout pnlCatalogoColoresLayout = new javax.swing.GroupLayout(pnlCatalogoColores);
        pnlCatalogoColores.setLayout(pnlCatalogoColoresLayout);
        pnlCatalogoColoresLayout.setHorizontalGroup(
            pnlCatalogoColoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 360, Short.MAX_VALUE)
        );
        pnlCatalogoColoresLayout.setVerticalGroup(
            pnlCatalogoColoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 355, Short.MAX_VALUE)
        );

        pnlColoresJuego.setBackground(new java.awt.Color(4, 10, 45));

        javax.swing.GroupLayout pnlColoresJuegoLayout = new javax.swing.GroupLayout(pnlColoresJuego);
        pnlColoresJuego.setLayout(pnlColoresJuegoLayout);
        pnlColoresJuegoLayout.setHorizontalGroup(
            pnlColoresJuegoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 180, Short.MAX_VALUE)
        );
        pnlColoresJuegoLayout.setVerticalGroup(
            pnlColoresJuegoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 355, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(88, 88, 88)
                .addComponent(pnlColoresJuego, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 99, Short.MAX_VALUE)
                .addComponent(pnlCatalogoColores, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(48, 48, 48))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(pnlCatalogoColores, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addGap(73, 73, 73)
                        .addComponent(pnlColoresJuego, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(84, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new ControladorConfiguracion().abrirConfigColores());
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlCatalogoColores;
    private javax.swing.JPanel pnlColoresJuego;
    // End of variables declaration//GEN-END:variables
}
