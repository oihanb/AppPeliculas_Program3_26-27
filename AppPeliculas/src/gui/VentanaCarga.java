package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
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
		pbCarga.setStringPainted(true);
		pbCarga.setForeground(Color.RED);

		lblEstado = new JLabel("Iniciando...");
		lblEstado.setHorizontalAlignment(JLabel.CENTER);
		lblEstado.setForeground(Color.GRAY);

		// comp a paneles
		pCentro.add(lblLogo, BorderLayout.CENTER);
		pSur.add(pbCarga);
		pSur.add(lblEstado);

		// hilo de carga (mueve progressbar y carga los datos)
		Thread hilo = new Thread(new Runnable() {

			@Override
			public void run() {
				lblEstado.setText("Preparando la BD...");
				GestorBD.inicializar();
				
				for (int i = 0; i < 99; i++) {
					pbCarga.setValue(i);
					if(i < 25) {
						lblEstado.setText("Cargando users...");
					}else if(i < 50) {
						lblEstado.setText("Cargando peliculas...");
					}else if(i < 75) {
						lblEstado.setText("Cargando valoraciones...");
					}else {
						lblEstado.setText("Ya casi está");
					}
					try {
						Thread.sleep(60); // (60ms) --> 0.06 x iteración --> 0.06 x 100 = 6s
					} catch (InterruptedException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
				
				// se cierra la de carga y se abre la de login/reg 
				// NOTA: opción de cambiar el orden y que primero vaya el login/reg al iniciar y despues se
				// abra la de carga
				SwingUtilities.invokeLater(new Runnable() {

					@Override
					public void run() {
						dispose();
						new VentanaLoginRegistro().setVisible(true);
					}
				});
			}
		});
		hilo.start();

		setVisible(true);
	}

	public static void main(String[] args) {
		new VentanaCarga();
	}
}
