package main;

import javax.swing.SwingUtilities;

import gui.VentanaCarga;

// Ventana de carga --> login/reg --> menu principal
public class Main {
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new VentanaCarga());
	}
}
