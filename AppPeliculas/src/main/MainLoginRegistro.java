package main;

import javax.swing.SwingUtilities;

import gui.VentanaLoginRegistro;

public class MainLoginRegistro {
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			VentanaLoginRegistro ventana = new VentanaLoginRegistro();
			ventana.setVisible(true);
		});
	}
}
