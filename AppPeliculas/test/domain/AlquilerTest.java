package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AlquilerTest {

	private Usuario usuario;
	private Pelicula pelicula;
	private final LocalDate fecha = LocalDate.of(2026, 12, 1);

	@BeforeEach
	void setUp() {
		// values()[0] para no depender de como se llamen las constantes de Rol y Genero
		usuario = new Usuario(1, "javi", "1234", "javi@mail.com", Rol.values()[0], 20.0, LocalDate.of(2026, 11, 1));
		pelicula = new Pelicula(1, "Alien", "Ridley Scott", 1979, 117, Genero.values()[0], "sinopsis", 9.99, 2.99);
	}

	private Alquiler alquiler(int dias) {
		return new Alquiler(1, usuario, pelicula, fecha, dias, Alquiler.calcularImporte(pelicula, dias));
	}

	@Test
	void tipoEsAlquiler() {
		assertEquals("Alquiler", alquiler(3).getTipo());
	}

	@Test
	void fechaFinEsFechaMasDias() {
		assertEquals(LocalDate.of(2026, 12, 4), alquiler(3).getFechaFin());
	}

	@Test
	void importeEsDiasPorPrecioAlquiler() {
		assertEquals(8.97, alquiler(3).getImporte(), 0.001);
	}

	@Test
	void permiteVerElDiaDelAlquilerYHastaElUltimoDia() {
		Alquiler a = alquiler(3);
		assertTrue(a.permiteVer(LocalDateTime.of(2026, 12, 1, 0, 0)));
		assertTrue(a.permiteVer(LocalDateTime.of(2026, 12, 3, 23, 59)));
	}

	@Test
	void noPermiteVerElDiaDeFinNiDespues() {
		Alquiler a = alquiler(3);
		assertFalse(a.permiteVer(LocalDateTime.of(2026, 12, 4, 0, 0)));
		assertFalse(a.permiteVer(LocalDateTime.of(2026, 12, 10, 12, 0)));
	}

	@Test
	void noPermiteVerAntesDelAlquiler() {
		assertFalse(alquiler(3).permiteVer(LocalDateTime.of(2026, 11, 30, 23, 59)));
	}

	@Test
	void alquilerDeUnDiaSoloValeElMismoDia() {
		Alquiler a = alquiler(1);
		assertTrue(a.permiteVer(LocalDateTime.of(2026, 12, 1, 18, 0)));
		assertFalse(a.permiteVer(LocalDateTime.of(2026, 12, 2, 0, 0)));
	}

	@Test
	void diasFueraDeRangoLanzanExcepcion() {
		assertThrows(IllegalArgumentException.class, () -> alquiler(Alquiler.DIAS_MIN - 1));
		assertThrows(IllegalArgumentException.class, () -> alquiler(Alquiler.DIAS_MAX + 1));
	}

	@Test
	void diasMinimoYMaximoSonValidos() {
		assertEquals(Alquiler.DIAS_MIN, alquiler(Alquiler.DIAS_MIN).getDias());
		assertEquals(Alquiler.DIAS_MAX, alquiler(Alquiler.DIAS_MAX).getDias());
	}
}
