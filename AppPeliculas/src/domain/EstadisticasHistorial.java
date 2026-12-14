package domain;

import java.time.LocalDate;
import java.util.List;

public class EstadisticasHistorial {
	
	private final int numCompras;
	private final int numAlquileres;
	private final int alquileresVigentes;
	private final double gastoCompras;
	private final double gastoAlquileres;

	
	public EstadisticasHistorial(List<Transaccion> transacciones, LocalDate hoy) {
		int compras = 0;
		int alquileres = 0;
		int vigentes = 0;
		double gastoC = 0;
		double gastoA = 0;

		for (Transaccion t : transacciones) {
			if (t instanceof Alquiler) {
				Alquiler alquiler = (Alquiler) t;
				alquileres++;
				gastoA += alquiler.getImporte();
				if (alquiler.getEstado(hoy) != Alquiler.Estado.CADUCADO) {
					vigentes++;
				}
			} else {
				compras++;
				gastoC += t.getImporte();
			}
		}

		this.numCompras = compras;
		this.numAlquileres = alquileres;
		this.alquileresVigentes = vigentes;
		this.gastoCompras = gastoC;
		this.gastoAlquileres = gastoA;
	}

	public int getNumCompras() {
		return numCompras;
	}

	public int getNumAlquileres() {
		return numAlquileres;
	}

	public int getNumTransacciones() {
		return numCompras + numAlquileres;
	}

	public int getAlquileresVigentes() {
		return alquileresVigentes;
	}

	public double getGastoCompras() {
		return gastoCompras;
	}

	public double getGastoAlquileres() {
		return gastoAlquileres;
	}

	public double getTotalGastado() {
		return gastoCompras + gastoAlquileres;
	}

	
	public double getGastoMedio() {
		int total = getNumTransacciones();
		return total == 0 ? 0 : getTotalGastado() / total;
	}

}
