package gui;

import java.util.Arrays;
import java.util.List;

import javax.swing.table.DefaultTableModel;

import db.GestorDatos;
import domain.Pelicula;

public class ModeloTablaCatalogo extends DefaultTableModel {
	private static final long serialVersionUID = 1L;

	private List<String> lTitulos = Arrays.asList("TÍTULO", "GÉNERO", "AÑO", "DURACIÓN", "NOTA");
	private List<Pelicula> lPeliculas;

	public ModeloTablaCatalogo(List<Pelicula> l) {
		this.lPeliculas = l;
	}

	@Override
	public int getRowCount() {
		if (lPeliculas == null) {
			return 0;
		}
		//una fila x peli
		return lPeliculas.size();
	}

	@Override
	public int getColumnCount() {
		return lTitulos.size();
	}

	@Override
	public String getColumnName(int column) {
		return lTitulos.get(column);
	}

	@Override
	public boolean isCellEditable(int row, int column) {
		return false;
	}

	@Override
	public Object getValueAt(int row, int column) {
		Pelicula p = lPeliculas.get(row);
		switch (column) {
		case 0:
			return p.getTitulo();
		case 1:
			return p.getGenero();
		case 2:
			return p.getAnyo();
		case 3:
			return p.getDuracionTexto();
		case 4:
			return GestorDatos.getNotaMedia(p);
		default:
			return null;
		}
	}

	// la peli que hay en la fila
	public Pelicula getPelicula(int row) {
		return lPeliculas.get(row);
	}
}
