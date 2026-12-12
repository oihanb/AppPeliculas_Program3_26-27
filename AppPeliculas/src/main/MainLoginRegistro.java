package main;

import javax.swing.SwingUtilities;

import db.GestorBD;
import gui.VentanaLoginRegistro;

// Para probar solo el login/registro (sin la ventana de carga)
public class MainLoginRegistro {
	public static void main(String[] args) {
		GestorBD.inicializar();
		SwingUtilities.invokeLater(() -> new VentanaLoginRegistro().setVisible(true));
	}
}
