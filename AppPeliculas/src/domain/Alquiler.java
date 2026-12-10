package domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

// se puede ver la peli durant un numero de dias FALTA TERMINARLA

public class Alquiler extends Transaccion{
	
    public static final int DIAS_MIN = 1;
    public static final int DIAS_MAX = 7;
    
    private final int dias;

	public Alquiler(int id, Usuario usuario, Pelicula pelicula, LocalDate fecha,int dias, double importe) {
		super(id, usuario, pelicula, fecha, importe); 
		if(dias<DIAS_MIN|| dias > DIAS_MAX) {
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
	
	public static double calcularImporte(Pelicula pelicula,int dias) {
		return pelicula.getPrecioAlquiler()*dias;
	}

	@Override
	public String getTipo() {
		return "Alquiler";
	}

	@Override
	public boolean permiteVer(LocalDateTime momento) {
		// TODO Auto-generated method stub
		LocalDate dia = momento.toLocalDate();
		return !dia.isBefore(getFecha()) && dia.isBefore(getFechaFin());
	}
	
	

}
