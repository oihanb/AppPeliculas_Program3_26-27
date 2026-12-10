package gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.swing.table.DefaultTableModel;

import domain.Pelicula;

public class ModeloTablaCatalogo extends DefaultTableModel {
	private static final long serialVersionUID = 1L;

	private List<String> lTitulos = Arrays.asList("TÍTULO", "GÉNERO", "AÑO", "DURACIÓN", "NOTA");
	private final List<Pelicula> lPeliculas;
	private final Map<Pelicula, Double> notasMedias;



	public ModeloTablaCatalogo(Map<Pelicula, Double> catalogo) {
		this.lPeliculas = new ArrayList<>(catalogo.keySet());
		this.notasMedias = catalogo;
	}

	@Override
	public int getRowCount() {
		if (lPeliculas == null) {
			return 0;

		}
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
		Pelicula p = getPelicula(row);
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
			return notasMedias.get(p);
		default:
			return null;
		}
	}

	public Pelicula getPelicula(int row) {
		return lPeliculas.get(row);
	}
}
