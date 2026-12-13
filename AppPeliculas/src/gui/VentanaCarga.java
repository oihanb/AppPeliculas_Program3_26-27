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
				String[] pasos = { "leyendo users", "cargando pelis", "preparando valoraciones", "Todo Listo" };
				for (int i = 0; i <= 100; i++) {
					if (i == 30) {
						//ahora con gestorBD
						GestorBD.inicializar();
					}
					pbCarga.setValue(i);
					lblEstado.setText(pasos[i / 26]); // 0-25, 26-51, 52-77, 78-100
					try {
						Thread.sleep(40); 
					} catch (InterruptedException e) {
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
