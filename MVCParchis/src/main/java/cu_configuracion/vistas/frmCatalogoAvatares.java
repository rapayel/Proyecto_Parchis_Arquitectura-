/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package vistas;

import controlador.ControladorConfiguracion;
import entidades.Avatar;
import interfaces.IObservador;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Vista del catalogo de avatares. Implementa IObservador: cuando el perfil
 * cambia de avatar, actualizar() refresca la imagen mostrada.
 * Diseno basado en el storyboard.
 *
 * @author Edgar Urias
 */
public class frmCatalogoAvatares extends javax.swing.JFrame implements IObservador {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(frmCatalogoAvatares.class.getName());

    private final javax.swing.JLabel lblImagen = new javax.swing.JLabel();
    private ControladorConfiguracion controlador;
    private List<Avatar> avatares;
    private int indiceActual;

    /**
     * Creates new form frmCatalogoAvatares
     */
    public frmCatalogoAvatares() {
        this(null);
    }

    public frmCatalogoAvatares(ControladorConfiguracion controlador) {
        this.controlador = controlador;
        initComponents();
        construirInterfaz();

        if (controlador != null) {
            controlador.agregarObservador(this);
            mostrarAvatares(controlador.obtenerCatalogoAvatares());
            cargarAvatar(controlador.obtenerAvatar());
        }

        setSize(900, 650);
        setLocationRelativeTo(null);
    }

    //crear la interfaz
    private void construirInterfaz() {
        java.awt.Container raiz = getContentPane();
        raiz.removeAll();
        raiz.setLayout(new BorderLayout());

        JPanel fondo = EstiloInterfaz.panelConFondo();
        raiz.add(fondo, BorderLayout.CENTER);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(EstiloInterfaz.AZUL);
        cabecera.setPreferredSize(new Dimension(0, 110));
        JLabel titulo = EstiloInterfaz.titulo("Catalogo de avatares", 46);
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 0));
        cabecera.add(titulo, BorderLayout.CENTER);
        fondo.add(cabecera, BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.CENTER;

        JButton btnAnterior = EstiloInterfaz.botonRedondeado("<<", EstiloInterfaz.AZUL_CLARO, 110, 110);
        btnAnterior.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        btnAnterior.addActionListener(this::btnAnteriorAvatarActionPerformed);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 25, 0, 25);
        centro.add(btnAnterior, gbc);

        jPanel1.removeAll();
        jPanel1.setLayout(new BorderLayout());
        jPanel1.setBackground(EstiloInterfaz.AZUL);
        jPanel1.setBorder(BorderFactory.createLineBorder(EstiloInterfaz.AZUL, 5));
        jPanel1.setPreferredSize(new Dimension(240, 240));
        Dimension tamañoImagen = new Dimension(230, 230);
        lblImagen.setPreferredSize(tamañoImagen);
        lblImagen.setMinimumSize(tamañoImagen);
        lblImagen.setMaximumSize(tamañoImagen);
        lblImagen.setHorizontalAlignment(SwingConstants.CENTER);
        lblImagen.setVerticalAlignment(SwingConstants.CENTER);
        jPanel1.add(lblImagen, BorderLayout.CENTER);
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        centro.add(jPanel1, gbc);

        JButton btnSiguiente = EstiloInterfaz.botonRedondeado(">>", EstiloInterfaz.AZUL_CLARO, 110, 110);
        btnSiguiente.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        btnSiguiente.addActionListener(this::btnSiguienteAvatarActionPerformed);
        gbc.gridx = 2;
        gbc.insets = new Insets(0, 25, 0, 25);
        centro.add(btnSiguiente, gbc);

        jLabel1.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        jLabel1.setForeground(java.awt.Color.WHITE);
        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(20, 0, 0, 0);
        centro.add(jLabel1, gbc);

        JButton btnSeleccionar = EstiloInterfaz.botonRedondeado(
                "Seleccionar avatar", EstiloInterfaz.VERDE, 180, 48);
        btnSeleccionar.addActionListener(evt -> {
            if (avatares != null && !avatares.isEmpty()) {
                seleccionarAvatar(avatares.get(indiceActual));
            }
        });
        gbc.gridy = 2;
        gbc.insets = new Insets(18, 0, 0, 0);
        centro.add(btnSeleccionar, gbc);

        fondo.add(centro, BorderLayout.CENTER);
    }


    public void mostrarAvatares(List<Avatar> avatares) {
        this.avatares = avatares;
        this.indiceActual = 0;
        if (this.avatares != null && !this.avatares.isEmpty()) {
            mostrarAvatar(this.avatares.get(0));
        }
    }

    public void seleccionarAvatar(Avatar avatar) {
        if (controlador == null || avatar == null) {
            return;
        }
        controlador.actualizarImagen(avatar); // notifica a todos los observadores
        dispose(); // igual que el frame de colores al guardar
    }

    public void mostrarMensaje(String mensaje) {
        javax.swing.JOptionPane.showMessageDialog(this, mensaje);
    }

    public void cambiarAvatar(int id) {
        if (avatares == null) {
            return;
        }
        for (int i = 0; i < avatares.size(); i++) {
            if (avatares.get(i).getIdAvatar() == id) {
                this.indiceActual = i;
                mostrarAvatar(avatares.get(i));
                return;
            }
        }
    }

    @Override
    public void actualizar() {
        if (controlador != null) {
            cargarAvatar(controlador.obtenerAvatar());
        }
    }

    private void cargarAvatar(Avatar avatar) {
        if (avatar == null) {
            return;
        }
        if (avatares != null) {
            for (int i = 0; i < avatares.size(); i++) {
                if (avatares.get(i).getIdAvatar() == avatar.getIdAvatar()) {
                    this.indiceActual = i;
                    break;
                }
            }
        }
        mostrarAvatar(avatar);
    }

    private void mostrarAvatar(Avatar avatar) {
        jLabel1.setText(avatar.getNombreAvatar() == null ? "" : avatar.getNombreAvatar());
        javax.swing.ImageIcon icono = EstiloInterfaz.iconoEscalado(avatar.getUrlAvatar(), 230);
        lblImagen.setIcon(icono);
        lblImagen.setText(icono == null ? "Sin imagen" : "");
        jPanel1.revalidate();
        jPanel1.repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnSiguienteAvatar = new javax.swing.JButton();
        btnAnteriorAvatar = new javax.swing.JButton();
        btnSeleccionarAvatar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(4, 10, 45));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 240, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 240, Short.MAX_VALUE)
        );

        jLabel1.setText("Nombre del avatar");

        btnSiguienteAvatar.setText(">>");
        btnSiguienteAvatar.addActionListener(this::btnSiguienteAvatarActionPerformed);

        btnAnteriorAvatar.setText("<<");
        btnAnteriorAvatar.addActionListener(this::btnAnteriorAvatarActionPerformed);

        btnSeleccionarAvatar.setText("Seleccionar avatar");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(173, 173, 173)
                        .addComponent(btnAnteriorAvatar)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnSiguienteAvatar))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(316, 316, 316)
                        .addComponent(btnSeleccionarAvatar))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(331, 331, 331)
                        .addComponent(jLabel1)))
                .addContainerGap(188, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(130, 130, 130)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(238, 238, 238)
                        .addComponent(btnSiguienteAvatar))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(240, 240, 240)
                        .addComponent(btnAnteriorAvatar)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 50, Short.MAX_VALUE)
                .addComponent(btnSeleccionarAvatar)
                .addGap(47, 47, 47))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAnteriorAvatarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnteriorAvatarActionPerformed
        if (avatares == null || avatares.isEmpty()) {
            return;
        }
        indiceActual = (indiceActual - 1 + avatares.size()) % avatares.size();
        mostrarAvatar(avatares.get(indiceActual));
    }//GEN-LAST:event_btnAnteriorAvatarActionPerformed

    private void btnSiguienteAvatarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSiguienteAvatarActionPerformed
        if (avatares == null || avatares.isEmpty()) {
            return;
        }
        indiceActual = (indiceActual + 1) % avatares.size();
        mostrarAvatar(avatares.get(indiceActual));
    }//GEN-LAST:event_btnSiguienteAvatarActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new ControladorConfiguracion().verCatalogoAvatares());
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnteriorAvatar;
    private javax.swing.JButton btnSeleccionarAvatar;
    private javax.swing.JButton btnSiguienteAvatar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
