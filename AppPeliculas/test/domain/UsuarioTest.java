package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UsuarioTest {
	
	private Usuario usuario;
	
	@BeforeEach
	
	void setUp() {
		usuario = new Usuario(1,"javi","1234","javi@mail.com",Rol.values()[0],20.0,LocalDate.of(2026, 11, 1));
	}
	
	@Test
	void recargarSumaSaldo() {
		usuario.recargar(10.5);
		assertEquals(30.5,usuario.getSaldo(),0.001);
	}
	
	@Test
	void recargarUnaCantidadNoPositivaLanzaExcepcion() {
		assertThrows(IllegalArgumentException.class, () -> usuario.recargar(0));
		assertThrows(IllegalArgumentException.class, () -> usuario.recargar(-5));
		assertEquals(20.0, usuario.getSaldo(), 0.001); // el saldo no cambia
	}
	@Test
	void pagarRestaDelSaldoYDevuelveTrue() {
		assertTrue(usuario.pagar(7.5));
		assertEquals(12.5, usuario.getSaldo(), 0.001);
	}

	@Test
	void pagarSinSaldoSuficienteDevuelveFalseYNoCambiaNada() {
		assertFalse(usuario.pagar(25));
		assertEquals(20.0, usuario.getSaldo(), 0.001);
	}

	@Test
	void sePuedePagarTodoElSaldo() {
		assertTrue(usuario.pagar(20.0));
		assertEquals(0.0, usuario.getSaldo(), 0.001);
	}

}
