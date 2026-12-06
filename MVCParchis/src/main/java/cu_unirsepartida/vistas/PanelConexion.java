package cu_unirsepartida.vistas;

import cu_unirsepartida.controlador.ControladorUnirsePartida;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;

/**
 * Zona izquierda de Unirse a Partida: dirección y puerto del servidor.
 *
 * @author Dario
 */
public class PanelConexion extends PanelTarjeta {
    private final JTextField txtHost;
    private final JTextField txtPuerto;
    private final JButton btnBuscar;
    private final JLabel lblAviso;
    private final ControladorUnirsePartida controlador;

    public PanelConexion(ControladorUnirsePartida controlador) {
        this.controlador = controlador;

        txtHost = new JTextField("localhost");
        txtHost.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtHost.setPreferredSize(new Dimension(260, 34));
        txtPuerto = new JTextField("5000");
        txtPuerto.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtPuerto.setPreferredSize(new Dimension(130, 34));
        btnBuscar = new BotonRedondeado("Buscar partida", BotonRedondeado.NARANJA, 170);
        lblAviso = new JLabel(" ");
        lblAviso.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblAviso.setForeground(new Color(160, 30, 30));

        btnBuscar.addActionListener(e -> buscarPartida());
        txtHost.addActionListener(e -> buscarPartida());
        txtPuerto.addActionListener(e -> buscarPartida());

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1;
        agregar(crearTitulo("Conexión con el servidor"), gbc, 0);
        agregar(crearEtiqueta("Dirección IP del servidor"), gbc, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        agregar(txtHost, gbc, 4);
        gbc.fill = GridBagConstraints.NONE;
        agregar(crearEtiqueta("Puerto"), gbc, 16);
        agregar(txtPuerto, gbc, 4);
        agregar(btnBuscar, gbc, 24);
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        agregar(lblAviso, gbc, 16);
    }

    private void agregar(Component componente, GridBagConstraints gbc, int espacioArriba) {
        gbc.insets = new Insets(espacioArriba, 0, 0, 0);
        add(componente, gbc);
    }

    private void buscarPartida() {
        if (!btnBuscar.isEnabled()) {
            return;
        }
        lblAviso.setText(" ");
        try {
            controlador.buscarPartida(txtHost.getText(), Integer.parseInt(txtPuerto.getText().trim()));
        } catch (NumberFormatException e) {
            lblAviso.setText("El puerto debe ser un número.");
            txtPuerto.requestFocusInWindow();
        } catch (IllegalArgumentException e) {
            lblAviso.setText(e.getMessage());
        }
    }

    public void setDireccion(String host, int puerto) {
        txtHost.setText(host);
        txtPuerto.setText(String.valueOf(puerto));
    }

    public void setHabilitado(boolean habilitado) {
        txtHost.setEnabled(habilitado);
        txtPuerto.setEnabled(habilitado);
        btnBuscar.setEnabled(habilitado);
    }
}
