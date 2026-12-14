package domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Alquiler extends Transaccion {

	public static final int DIAS_MIN = 1;
	public static final int DIAS_MAX = 7;

	public static final int DIAS_AVISO = 2;

	public enum Estado {
		ACTIVO, POR_CADUCAR, CADUCADO
	}

	private final int dias;

	public Alquiler(int id, Usuario usuario, Pelicula pelicula, LocalDate fecha, int dias, double importe) {
		super(id, usuario, pelicula, fecha, importe);
		if (dias < DIAS_MIN || dias > DIAS_MAX) {
			throw new IllegalArgumentException("los dias deben estar entre " + DIAS_MIN + " y " + DIAS_MAX);
		}
		this.dias = dias;
	}

	public int getDias() {
		return dias;
	}

	public LocalDate getFechaFin() {
		return getFecha().plusDays(dias);
	}

	public static double calcularImporte(Pelicula pelicula, int dias) {
		return pelicula.getPrecioAlquiler() * dias;
	}

	public int getDiasRestantes(LocalDate hoy) {
		long restantes = ChronoUnit.DAYS.between(hoy, getFechaFin());
		return (int) Math.min(dias, Math.max(0, restantes));
	}

	public Estado getEstado(LocalDate hoy) {
		int restantes = getDiasRestantes(hoy);
		if (restantes == 0) {
			return Estado.CADUCADO;
		}
		if (restantes <= DIAS_AVISO) {
			return Estado.POR_CADUCAR;
		}
		return Estado.ACTIVO;
	}

	@Override
	public String getTipo() {
		return "Alquiler";
	}


	@Override
	public boolean permiteVer(LocalDateTime momento) {
		LocalDate dia = momento.toLocalDate();
		return !dia.isBefore(getFecha()) && dia.isBefore(getFechaFin());
	}
}