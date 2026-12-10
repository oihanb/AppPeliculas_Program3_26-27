package main;

import java.io.IOException;
import java.sql.SQLException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import db.GestorBD;
import gui.VentanaLoginRegistro;

public class MainLoginRegistro {
	public static void main(String[] args) {

		try {
			GestorBD.inicializar();
		} catch (IOException | SQLException e) {
			SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
					"No se pudo preparar la base de datos: " + e.getMessage(),
					"AppPeliculas", JOptionPane.ERROR_MESSAGE));
			return;
		}
		SwingUtilities.invokeLater(() -> {
			VentanaLoginRegistro ventana = new VentanaLoginRegistro();
			ventana.setVisible(true);
		});
	}
}
