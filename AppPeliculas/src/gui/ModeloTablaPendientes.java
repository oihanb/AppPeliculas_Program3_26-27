package gui;

import java.util.Arrays;
import java.util.List;

import javax.swing.table.DefaultTableModel;

import db.GestorDatos;
import domain.Pelicula;
import domain.Usuario;

public class ModeloTablaPendientes extends DefaultTableModel {
	private static final long serialVersionUID = 1L;

	private List<String> lTitulos = Arrays.asList("TÍTULO", "DURACIÓN", "¿LA PUEDO VER?");
	private List<Pelicula> lPeliculas;
	private Usuario usuario;

	public ModeloTablaPendientes(List<Pelicula> l, Usuario u) {
		this.lPeliculas = l;
		this.usuario = u;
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
		Pelicula p = lPeliculas.get(row);
		switch (column) {
		case 0:
			return p.getTitulo();
		case 1:
			return p.getDuracionTexto();
		case 2:
			// comprada, alquilada o null
			String como = GestorDatos.comoPuedeVer(usuario, p);
			if (como == null) {
				return "No";
			}
			return "Sí (" + como.toLowerCase() + ")";
		default:
			return null;
		}
	}

	public Pelicula getPelicula(int row) {
		return lPeliculas.get(row);
	}
}
