package gui;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;

import javax.swing.table.DefaultTableModel;

import domain.Compra;
import domain.Pelicula;
import domain.Transaccion;

public class ModeloTablaPendientes extends DefaultTableModel {
	private static final long serialVersionUID = 1L;

	private List<String> lTitulos = Arrays.asList("TÍTULO", "DURACIÓN", "¿LA PUEDO VER?", "PRIORIDAD");
	private List<Pelicula> lPeliculas;
	private List<Transaccion> transacciones;
	private Map<Pelicula, Integer> prioridades;

	public ModeloTablaPendientes(Map<Pelicula, Integer> pendientes, List<Transaccion> transacciones) {
		this.lPeliculas = new ArrayList<>(pendientes.keySet());
		this.prioridades = pendientes;
		this.transacciones = transacciones;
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
			LocalDateTime ahora = LocalDateTime.now();
			boolean alquilada = false;
			for (Transaccion transaccion : transacciones) {
				if (transaccion.getPelicula().getId() == p.getId() && transaccion.permiteVer(ahora)) {
					if (transaccion instanceof Compra) {
						return "Sí (comprada)";
					}
					alquilada = true;
				}
			}
			return alquilada ? "Sí (alquilada)" : "No";
		case 3:
			return getPrioridad(row);
		default:
			return null;
		}
	}

	public Pelicula getPelicula(int row) {
		return lPeliculas.get(row);
	}

	public int getPrioridad(int row) {
		return prioridades.get(getPelicula(row));
	}
}
