package db;

import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import domain.Compra;
import domain.EntradaLista;
import domain.Genero;
import domain.Pelicula;
import domain.Rol;
import domain.TipoLista;
import domain.Transaccion;
import domain.Usuario;
import domain.Valoracion;


//datos de la app, static para usarlos desde donde necesitemos (GestorDatos.getPeliculas())
public class GestorDatos {
	private static List<Usuario> usuarios = new ArrayList<>();
	private static List<Pelicula> peliculas = new ArrayList<>();
	private static List<EntradaLista> entradas = new ArrayList<>(); // Mi lista, Pendientes y Vistas
	private static List<Transaccion> transacciones = new ArrayList<>(); // compras y alquileres

	//carga datos --> se llama desde hilo de la ventana de carga
	public static void cargarDatos() {
		usuarios.clear();
		peliculas.clear();
		entradas.clear();
		transacciones.clear();
		cargarUsuarios("resources/data/usuarios.csv");
		cargarPeliculas("resources/data/peliculas.csv");
		cargarValoracionesEjemplo();
		cargarListasEjemplo();

	}

	private static void cargarUsuarios(String file) {
		File f = new File(file);
		if (f.exists()) {
			try {
				Scanner sc = new Scanner(f);
				sc.nextLine(); // la primera línea son los títulos
				while (sc.hasNextLine()) {
					String linea = sc.nextLine();
					String[] campos = linea.split(";");
					int id = usuarios.size() + 1;
					String username = campos[0];
					String contrasena = campos[1];
					String email = campos[2];
					Rol rol = Rol.valueOf(campos[3]);
					double saldo = Double.parseDouble(campos[4]);
					LocalDate fechaAlta = LocalDate.parse(campos[5]);
					usuarios.add(new Usuario(id, username, contrasena, email, rol, saldo, fechaAlta));
				}
				sc.close();
			} catch (FileNotFoundException e) {
				e.printStackTrace();
			}
		}
	}
	
	/* Listas y compras/alquileres del usuario de prueba, para que las ventanas no salgan vacías */
	private static void cargarListasEjemplo() {
		Usuario u = buscarUsuario("usuario");
		LocalDate hoy = LocalDate.now();
		anadirALista(u, buscarPelicula("Interstellar"), TipoLista.GUARDADAS);
		anadirALista(u, buscarPelicula("El viaje de Chihiro"), TipoLista.GUARDADAS);
		anadirALista(u, buscarPelicula("Parásitos"), TipoLista.GUARDADAS);
		anadirALista(u, buscarPelicula("La La Land"), TipoLista.GUARDADAS);
		anadirALista(u, buscarPelicula("El Padrino"), TipoLista.PENDIENTES);
		anadirALista(u, buscarPelicula("Alien"), TipoLista.PENDIENTES);
		anadirALista(u, buscarPelicula("Coco"), TipoLista.PENDIENTES);
		anadirALista(u, buscarPelicula("Toy Story"), TipoLista.PENDIENTES);
		anadirALista(u, buscarPelicula("Los otros"), TipoLista.PENDIENTES);
		anadirALista(u, buscarPelicula("Matrix"), TipoLista.VISTAS);
		// Dos compras de ejemplo
		// TODO: después del pull de main (con el Alquiler de Javi) añadir también alquileres
		Pelicula p1 = buscarPelicula("Interstellar");
		Pelicula p4 = buscarPelicula("El Padrino");
		transacciones.add(new Compra(1, u, p1, hoy.minusDays(20), p1.getPrecioCompra()));
		transacciones.add(new Compra(4, u, p4, hoy.minusDays(3), p4.getPrecioCompra()));
	}

	private static void cargarPeliculas(String file) {
		File f = new File(file);
		if (f.exists()) {
			try {
				Scanner sc = new Scanner(f);
				sc.nextLine();
				while (sc.hasNextLine()) {
					String linea = sc.nextLine();
					String[] campos = linea.split(";");
					int id = peliculas.size() + 1;
					String titulo = campos[0];
					String director = campos[1];
					int anyo = Integer.parseInt(campos[2]);
					int duracion = Integer.parseInt(campos[3]);
					Genero genero = Genero.valueOf(campos[4]);
					String sinopsis = campos[5];
					double precioCompra = Double.parseDouble(campos[6]);
					double precioAlquiler = Double.parseDouble(campos[7]);
					peliculas.add(new Pelicula(id, titulo, director, anyo, duracion, genero, sinopsis, precioCompra,
							precioAlquiler));
				}
				sc.close();
			} catch (FileNotFoundException e) {
				e.printStackTrace();
			}
		}
	}

	// cada user pone una nota a CADA peli (asi no sale vacia la columna NOTA)
	private static void cargarValoracionesEjemplo() {
		int[] notas = {5, 5, 5, 4, 5, 4, 4, 5, 4, 4, 5, 4, 4, 4, 5, 4, 3, 3, 5, 4, 4, 4, 4};
		Usuario admin = buscarUsuario("admin");
		Usuario usuario = buscarUsuario("usuario");
		for (int i = 0; i < peliculas.size(); i++) {
			Pelicula p = peliculas.get(i);
			int nota = notas[i % notas.length];
			p.addValoracion(new Valoracion(nota, "", LocalDate.of(2026, 9, 10), admin, p));
			// meter a futuro que no salgan solo notas enteras
			p.addValoracion(new Valoracion(nota, "", LocalDate.of(2026, 10, 5), usuario, p));
		}
	}

	// parte de usuario
	
	public static Usuario login(String username, String contrasena) {
		Usuario u = buscarUsuario(username);
		if (u != null && u.getContrasena().equals(contrasena)) {
			return u;
		}
		return null;
	}

	public static Usuario registrar(String username, String contrasena, String email) {
		if (buscarUsuario(username) != null) {
			throw new IllegalArgumentException("Ese nombre de usuario ya existe.");
		}
		int id = usuarios.size() + 1;
		Usuario nuevo = new Usuario(id, username, contrasena, email, Rol.USUARIO, 10, LocalDate.now());
		usuarios.add(nuevo);
		return nuevo;
	}

	public static Usuario buscarUsuario(String username) {
		for (Usuario u : usuarios) {
			if (u.getUsername().equalsIgnoreCase(username.trim())) {
				return u;
			}
		}
		return null;
	}

	public static List<Usuario> getUsuarios() {
		return usuarios;
	}

	//parte de pelis
	
	public static List<Pelicula> getPeliculas() {
		return peliculas;
	}

	public static Pelicula buscarPelicula(String titulo) {
		for (Pelicula p : peliculas) {
			if (p.getTitulo().equals(titulo)) {
				return p;
			}
		}
		return null;
	}

	// la media (sin valoraciones -> un 0)
	public static double getNotaMedia(Pelicula p) {
		if (p.getValoraciones().isEmpty()) {
			return 0;
		}
		double suma = 0;
		for (Valoracion v : p.getValoraciones()) {
			suma = suma + v.getNota();
		}
		return suma / p.getValoraciones().size();
	}
	
	// las listas(Mi lista, Pendientes, Vistas)
	// pelis de una lista de un user
	public static List<Pelicula> getLista(Usuario u, TipoLista tipo) {
		List<Pelicula> lista = new ArrayList<>();
		for (EntradaLista e : entradas) {
			if (e.getUsuario().equals(u) && e.getTipo() == tipo) {
				lista.add(e.getPelicula());
			}
		}
		return lista;
	}
	public static boolean estaEnLista(Usuario u, Pelicula p, TipoLista tipo) {
		for (EntradaLista e : entradas) {
			if (e.getUsuario().equals(u) && e.getPelicula().equals(p) && e.getTipo() == tipo) {
				return true;
			}
		}
		return false;
	}
	public static void anadirALista(Usuario u, Pelicula p, TipoLista tipo) {
		//sin rep
		if (!estaEnLista(u, p, tipo)) { 
			entradas.add(new EntradaLista(u, p, tipo, LocalDate.now(), 2));
		}
	}
	public static void quitarDeLista(Usuario u, Pelicula p, TipoLista tipo) {
		for (int i = 0; i < entradas.size(); i++) {
			EntradaLista e = entradas.get(i);
			if (e.getUsuario().equals(u) && e.getPelicula().equals(p) && e.getTipo() == tipo) {
				entradas.remove(i);
				return;
			}
		}
	}
	//valoraciones
	public static void valorar(Valoracion v) {
		v.getPelicula().addValoracion(v);
	}
	//transacciones (compras y alquileres)
	public static List<Transaccion> getTransacciones(Usuario u) {
		List<Transaccion> lista = new ArrayList<>();
		for (Transaccion t : transacciones) {
			if (t.getUsuario().equals(u)) {
				lista.add(t);
			}
		}
		return lista;
	}
	// comprada / alquilada / null -> no disponible
	public static String comoPuedeVer(Usuario u, Pelicula p) {
		LocalDateTime ahora = LocalDateTime.now();
		String resultado = null;
		for (Transaccion t : getTransacciones(u)) {
			if (t.getPelicula().equals(p) && t.permiteVer(ahora)) {
				if (t instanceof Compra) {
					return "Comprada"; // si la compra, alquilada de lo mismo
				}
				resultado = "Alquilada";
			}
		}
		return resultado;
	}
	public static boolean puedeVer(Usuario u, Pelicula p) {
		return comoPuedeVer(u, p) != null;
	}
}
