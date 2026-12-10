package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;

import db.GestorBD;

public class VentanaCarga extends JFrame {
	private static final long serialVersionUID = 1L;

	private JPanel pCentro, pSur;
	private JLabel lblLogo, lblEstado;
	private JProgressBar pbCarga;

	public VentanaCarga() {
		super();

		// propiedades
		setTitle("DeustoFlix");
		setSize(500, 280);
		setLocationRelativeTo(null);
		setResizable(false);
		setDefaultCloseOperation(EXIT_ON_CLOSE);

		// paneles
		pCentro = new JPanel(new BorderLayout());
		pCentro.setBackground(Color.WHITE);
		pSur = new JPanel(new GridLayout(2, 1, 0, 8));
		pSur.setBackground(Color.WHITE);
		pSur.setBorder(BorderFactory.createEmptyBorder(0, 50, 35, 50));
		add(pCentro, BorderLayout.CENTER);
		add(pSur, BorderLayout.SOUTH);

		// componentes
		lblLogo = new JLabel("DEUSTOFLIX");
		lblLogo.setHorizontalAlignment(JLabel.CENTER);
		lblLogo.setFont(new Font(Font.SANS_SERIF, Font.BOLD + Font.ITALIC, 48));
		lblLogo.setForeground(Color.RED);

		pbCarga = new JProgressBar(0, 100);
		pbCarga.setIndeterminate(true);
		pbCarga.setForeground(Color.RED);

		lblEstado = new JLabel("Iniciando...");
		lblEstado.setHorizontalAlignment(JLabel.CENTER);
		lblEstado.setForeground(Color.GRAY);

		// comp a paneles
		pCentro.add(lblLogo, BorderLayout.CENTER);
		pSur.add(pbCarga);
		pSur.add(lblEstado);

		Thread hilo = new Thread(() -> {
			try {
				GestorBD.inicializar();
			} catch (IOException | SQLException ex) {
				SwingUtilities.invokeLater(() -> {
					JOptionPane.showMessageDialog(this, "No se pudo preparar la base de datos. " + ex.getMessage(),
							"Error de base de datos", JOptionPane.ERROR_MESSAGE);
					dispose();
				});
				return;
			}
			SwingUtilities.invokeLater(() -> {
				new VentanaLoginRegistro().setVisible(true);
				dispose();
			});
		}, "carga-bd");

		setVisible(true);
		hilo.start();
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(VentanaCarga::new);
	}
}
