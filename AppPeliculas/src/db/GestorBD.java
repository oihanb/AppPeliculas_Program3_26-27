package db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import domain.Alquiler;
import domain.Compra;
import domain.Genero;
import domain.Pelicula;
import domain.Rol;
import domain.TipoLista;
import domain.Transaccion;
import domain.Usuario;
import domain.Valoracion;

// Base de datos de DeustoFlix (SQLite)
// Como en clase: CONNECTION_STRING y cada método abre su conexión con try-with-resources.
// Todo es static para usarlo desde cualquier ventana: GestorBD.getPeliculas(), GestorBD.login(...)
public class GestorBD {

	private static final String DB_FILE = "resources/db/deustoflix.db";
	private static final String CONNECTION_STRING = "jdbc:sqlite:" + DB_FILE;

	// se carga el driver una sola vez, al usar la clase por primera vez
	static {
		try {
			Class.forName("org.sqlite.JDBC");
		} catch (ClassNotFoundException e) {
			System.err.println("No se pudo cargar el driver de SQLite: " + e.getMessage());
		}
	}

	// ---------------------------------------------------------------
	// CREAR LA BD
	// ---------------------------------------------------------------

	// Se llama desde el hilo de VentanaCarga.
	// Si la BD no existe: crea las tablas y mete los datos de los CSV.
	public static void inicializar() {
		File f = new File(DB_FILE);
		if (!f.exists()) {
			f.getParentFile().mkdirs(); // crea resources/db si no está
			crearTablas();
			cargarDatosIniciales();
		}
	}

	// Borra el fichero de la BD (para empezar de cero)
	public static void borrarBD() {
		File f = new File(DB_FILE);
		if (f.exists()) {
			f.delete();
		}
	}

	private static void crearTablas() {
		String sqlUsuario = "CREATE TABLE IF NOT EXISTS usuario ("
				+ "id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "username TEXT NOT NULL, "
				+ "contrasena TEXT NOT NULL, "
				+ "email TEXT, "
				+ "rol TEXT NOT NULL, "
				+ "saldo REAL NOT NULL, "
				+ "fecha_alta TEXT NOT NULL)";

		String sqlPelicula = "CREATE TABLE IF NOT EXISTS pelicula ("
				+ "id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "titulo TEXT NOT NULL, "
				+ "director TEXT, "
				+ "anyo INTEGER, "
				+ "duracion INTEGER, "
				+ "genero TEXT NOT NULL, "
				+ "sinopsis TEXT, "
				+ "precio_compra REAL, "
				+ "precio_alquiler REAL)";

		// Mi lista (GUARDADAS), PENDIENTES y VISTAS
		String sqlEntradaLista = "CREATE TABLE IF NOT EXISTS entrada_lista ("
				+ "usuario_id INTEGER NOT NULL, "
				+ "pelicula_id INTEGER NOT NULL, "
				+ "tipo TEXT NOT NULL, "
				+ "fecha TEXT NOT NULL, "
				+ "prioridad INTEGER, "
				+ "PRIMARY KEY (usuario_id, pelicula_id, tipo), "
				+ "FOREIGN KEY (usuario_id) REFERENCES usuario(id), "
				+ "FOREIGN KEY (pelicula_id) REFERENCES pelicula(id))";

		// un usuario solo puede valorar una vez cada peli
		String sqlValoracion = "CREATE TABLE IF NOT EXISTS valoracion ("
				+ "usuario_id INTEGER NOT NULL, "
				+ "pelicula_id INTEGER NOT NULL, "
				+ "nota INTEGER NOT NULL, "
				+ "comentario TEXT, "
				+ "fecha TEXT NOT NULL, "
				+ "PRIMARY KEY (usuario_id, pelicula_id), "
				+ "FOREIGN KEY (usuario_id) REFERENCES usuario(id), "
				+ "FOREIGN KEY (pelicula_id) REFERENCES pelicula(id))";

		// compras y alquileres (tipo = "Compra" o "Alquiler"; dias = 0 en las compras)
		String sqlTransaccion = "CREATE TABLE IF NOT EXISTS transaccion ("
				+ "id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "usuario_id INTEGER NOT NULL, "
				+ "pelicula_id INTEGER NOT NULL, "
				+ "tipo TEXT NOT NULL, "
				+ "fecha TEXT NOT NULL, "
				+ "importe REAL NOT NULL, "
				+ "dias INTEGER, "
				+ "FOREIGN KEY (usuario_id) REFERENCES usuario(id), "
				+ "FOREIGN KEY (pelicula_id) REFERENCES pelicula(id))";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				Statement st = con.createStatement()) {
			st.executeUpdate(sqlUsuario);
			st.executeUpdate(sqlPelicula);
			st.executeUpdate(sqlEntradaLista);
			st.executeUpdate(sqlValoracion);
			st.executeUpdate(sqlTransaccion);
		} catch (SQLException e) {
			System.err.println("Error al crear las tablas: " + e.getMessage());
		}
	}

	// Lee los CSV con GestorDatos (la carga de datos de Gonzalo) y lo mete todo en la BD:
	// usuarios, películas, valoraciones, listas y compras de ejemplo.
	private static void cargarDatosIniciales() {
		GestorDatos.cargarDatos();

		for (Usuario u : GestorDatos.getUsuarios()) {
			insertarUsuario(u);
		}
		for (Pelicula p : GestorDatos.getPeliculas()) {
			insertarPelicula(p);
			for (Valoracion v : p.getValoraciones()) {
				valorar(v);
			}
		}
		for (Usuario u : GestorDatos.getUsuarios()) {
			for (TipoLista tipo : TipoLista.values()) {
				for (Pelicula p : GestorDatos.getLista(u, tipo)) {
					anadirALista(u, p, tipo);
				}
			}
			for (Transaccion t : GestorDatos.getTransacciones(u)) {
				insertarTransaccion(t);
			}
		}
	}

	// ---------------------------------------------------------------
	// USUARIOS
	// ---------------------------------------------------------------

	// inserta un usuario con su id (solo para los datos iniciales)
	private static void insertarUsuario(Usuario u) {
		String sql = "INSERT INTO usuario (id, username, contrasena, email, rol, saldo, fecha_alta) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?)";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setInt(1, u.getId());
			pst.setString(2, u.getUsername());
			pst.setString(3, u.getContrasena());
			pst.setString(4, u.getEmail());
			pst.setString(5, u.getRol().toString());
			pst.setDouble(6, u.getSaldo());
			pst.setString(7, u.getFechaAlta().toString());
			pst.executeUpdate();
		} catch (SQLException e) {
			System.err.println("Error al insertar el usuario " + u.getUsername() + ": " + e.getMessage());
		}
	}

	// crea un Usuario con la fila actual del ResultSet
	private static Usuario crearUsuario(ResultSet rs) throws SQLException {
		int id = rs.getInt("id");
		String username = rs.getString("username");
		String contrasena = rs.getString("contrasena");
		String email = rs.getString("email");
		Rol rol = Rol.valueOf(rs.getString("rol"));
		double saldo = rs.getDouble("saldo");
		LocalDate fechaAlta = LocalDate.parse(rs.getString("fecha_alta"));
		return new Usuario(id, username, contrasena, email, rol, saldo, fechaAlta);
	}

	// devuelve el usuario si el nombre y la contraseña son correctos; si no, null
	public static Usuario login(String username, String contrasena) {
		String sql = "SELECT * FROM usuario WHERE username = ? AND contrasena = ?";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setString(1, username.trim());
			pst.setString(2, contrasena);
			ResultSet rs = pst.executeQuery();
			if (rs.next()) {
				return crearUsuario(rs);
			}
		} catch (SQLException e) {
			System.err.println("Error al hacer login: " + e.getMessage());
		}
		return null;
	}

	// busca un usuario por su nombre (null si no existe)
	public static Usuario getUsuario(String username) {
		String sql = "SELECT * FROM usuario WHERE username = ?";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setString(1, username.trim());
			ResultSet rs = pst.executeQuery();
			if (rs.next()) {
				return crearUsuario(rs);
			}
		} catch (SQLException e) {
			System.err.println("Error al buscar el usuario " + username + ": " + e.getMessage());
		}
		return null;
	}

	public static List<Usuario> getUsuarios() {
		List<Usuario> usuarios = new ArrayList<>();
		String sql = "SELECT * FROM usuario";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				Statement st = con.createStatement()) {
			ResultSet rs = st.executeQuery(sql);
			while (rs.next()) {
				usuarios.add(crearUsuario(rs));
			}
		} catch (SQLException e) {
			System.err.println("Error al cargar los usuarios: " + e.getMessage());
		}
		return usuarios;
	}

	// Crea la cuenta (rol USUARIO y 10 € de saldo) y la devuelve con el id que le ha dado la BD.
	// Si los datos no valen, lanza IllegalArgumentException con el mensaje para el JOptionPane.
	public static Usuario registrar(String username, String contrasena, String email) {
		if (username == null || username.isBlank()) {
			throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
		}
		if (contrasena == null || contrasena.length() < 4) {
			throw new IllegalArgumentException("La contraseña debe tener al menos 4 caracteres.");
		}
		if (email == null || !email.contains("@")) {
			throw new IllegalArgumentException("Introduce un email válido.");
		}
		if (getUsuario(username) != null) {
			throw new IllegalArgumentException("Ese nombre de usuario ya existe.");
		}

		String sql = "INSERT INTO usuario (username, contrasena, email, rol, saldo, fecha_alta) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setString(1, username.trim());
			pst.setString(2, contrasena);
			pst.setString(3, email.trim());
			pst.setString(4, Rol.USUARIO.toString());
			pst.setDouble(5, 10);
			pst.setString(6, LocalDate.now().toString());
			pst.executeUpdate();
		} catch (SQLException e) {
			System.err.println("Error al registrar el usuario " + username + ": " + e.getMessage());
			return null;
		}
		// el id lo pone la BD: se recupera con un SELECT por el nombre (como en clase)
		return getUsuario(username);
	}

	// guarda en la BD el saldo que tiene ahora el objeto Usuario
	public static boolean actualizarSaldo(Usuario u) {
		String sql = "UPDATE usuario SET saldo = ? WHERE id = ?";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setDouble(1, u.getSaldo());
			pst.setInt(2, u.getId());
			return pst.executeUpdate() == 1;
		} catch (SQLException e) {
			System.err.println("Error al actualizar el saldo de " + u.getUsername() + ": " + e.getMessage());
		}
		return false;
	}

	// ---------------------------------------------------------------
	// PELÍCULAS
	// ---------------------------------------------------------------

	// inserta una película con su id (solo para los datos iniciales)
	private static void insertarPelicula(Pelicula p) {
		String sql = "INSERT INTO pelicula (id, titulo, director, anyo, duracion, genero, sinopsis, "
				+ "precio_compra, precio_alquiler) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setInt(1, p.getId());
			pst.setString(2, p.getTitulo());
			pst.setString(3, p.getDirector());
			pst.setInt(4, p.getAnyo());
			pst.setInt(5, p.getDuracionMin());
			pst.setString(6, p.getGenero().toString());
			pst.setString(7, p.getSinopsis());
			pst.setDouble(8, p.getPrecioCompra());
			pst.setDouble(9, p.getPrecioAlquiler());
			pst.executeUpdate();
		} catch (SQLException e) {
			System.err.println("Error al insertar la película " + p.getTitulo() + ": " + e.getMessage());
		}
	}

	// crea una Pelicula con la fila actual del ResultSet
	private static Pelicula crearPelicula(ResultSet rs) throws SQLException {
		int id = rs.getInt("id");
		String titulo = rs.getString("titulo");
		String director = rs.getString("director");
		int anyo = rs.getInt("anyo");
		int duracion = rs.getInt("duracion");
		Genero genero = Genero.valueOf(rs.getString("genero"));
		String sinopsis = rs.getString("sinopsis");
		double precioCompra = rs.getDouble("precio_compra");
		double precioAlquiler = rs.getDouble("precio_alquiler");
		return new Pelicula(id, titulo, director, anyo, duracion, genero, sinopsis, precioCompra, precioAlquiler);
	}

	// Todas las películas, cada una con sus valoraciones (para la nota media)
	public static List<Pelicula> getPeliculas() {
		List<Pelicula> peliculas = new ArrayList<>();
		List<Usuario> usuarios = getUsuarios();

		String sqlPelicula = "SELECT * FROM pelicula";
		String sqlValoracion = "SELECT * FROM valoracion WHERE pelicula_id = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstPelicula = con.prepareStatement(sqlPelicula);
				PreparedStatement pstValoracion = con.prepareStatement(sqlValoracion)) {
			ResultSet rs = pstPelicula.executeQuery();
			while (rs.next()) {
				Pelicula p = crearPelicula(rs);

				// sus valoraciones (un PreparedStatement dentro del bucle del otro, como en el examen)
				pstValoracion.setInt(1, p.getId());
				ResultSet rsVal = pstValoracion.executeQuery();
				while (rsVal.next()) {
					int nota = rsVal.getInt("nota");
					String comentario = rsVal.getString("comentario");
					LocalDate fecha = LocalDate.parse(rsVal.getString("fecha"));
					Usuario autor = buscarUsuario(usuarios, rsVal.getInt("usuario_id"));
					p.addValoracion(new Valoracion(nota, comentario, fecha, autor, p));
				}
				rsVal.close();

				peliculas.add(p);
			}
		} catch (SQLException e) {
			System.err.println("Error al cargar las películas: " + e.getMessage());
		}
		return peliculas;
	}

	// una película por su id (null si no existe)
	public static Pelicula getPelicula(int id) {
		for (Pelicula p : getPeliculas()) {
			if (p.getId() == id) {
				return p;
			}
		}
		return null;
	}

	// media de las notas (sin valoraciones -> 0). La película tiene que venir de getPeliculas().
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

	private static Usuario buscarUsuario(List<Usuario> usuarios, int id) {
		for (Usuario u : usuarios) {
			if (u.getId() == id) {
				return u;
			}
		}
		return null;
	}

	private static Pelicula buscarPelicula(List<Pelicula> peliculas, int id) {
		for (Pelicula p : peliculas) {
			if (p.getId() == id) {
				return p;
			}
		}
		return null;
	}

	// ---------------------------------------------------------------
	// LISTAS (Mi lista = GUARDADAS, PENDIENTES, VISTAS)
	// ---------------------------------------------------------------

	// las películas de una lista de un usuario
	public static List<Pelicula> getLista(Usuario u, TipoLista tipo) {
		List<Pelicula> lista = new ArrayList<>();
		List<Pelicula> peliculas = getPeliculas();

		String sql = "SELECT pelicula_id FROM entrada_lista WHERE usuario_id = ? AND tipo = ?";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setInt(1, u.getId());
			pst.setString(2, tipo.toString());
			ResultSet rs = pst.executeQuery();
			while (rs.next()) {
				Pelicula p = buscarPelicula(peliculas, rs.getInt("pelicula_id"));
				if (p != null) {
					lista.add(p);
				}
			}
		} catch (SQLException e) {
			System.err.println("Error al cargar la lista " + tipo + ": " + e.getMessage());
		}
		return lista;
	}

	public static boolean estaEnLista(Usuario u, Pelicula p, TipoLista tipo) {
		String sql = "SELECT * FROM entrada_lista WHERE usuario_id = ? AND pelicula_id = ? AND tipo = ?";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setInt(1, u.getId());
			pst.setInt(2, p.getId());
			pst.setString(3, tipo.toString());
			ResultSet rs = pst.executeQuery();
			return rs.next();
		} catch (SQLException e) {
			System.err.println("Error al comprobar la lista " + tipo + ": " + e.getMessage());
		}
		return false;
	}

	// añade la peli a la lista (si ya está, no hace nada y devuelve false)
	public static boolean anadirALista(Usuario u, Pelicula p, TipoLista tipo) {
		if (estaEnLista(u, p, tipo)) {
			return false;
		}
		String sql = "INSERT INTO entrada_lista (usuario_id, pelicula_id, tipo, fecha, prioridad) "
				+ "VALUES (?, ?, ?, ?, ?)";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setInt(1, u.getId());
			pst.setInt(2, p.getId());
			pst.setString(3, tipo.toString());
			pst.setString(4, LocalDate.now().toString());
			pst.setInt(5, 2); // prioridad media por defecto
			return pst.executeUpdate() == 1;
		} catch (SQLException e) {
			System.err.println("Error al añadir a la lista " + tipo + ": " + e.getMessage());
		}
		return false;
	}

	public static boolean quitarDeLista(Usuario u, Pelicula p, TipoLista tipo) {
		String sql = "DELETE FROM entrada_lista WHERE usuario_id = ? AND pelicula_id = ? AND tipo = ?";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setInt(1, u.getId());
			pst.setInt(2, p.getId());
			pst.setString(3, tipo.toString());
			return pst.executeUpdate() == 1;
		} catch (SQLException e) {
			System.err.println("Error al quitar de la lista " + tipo + ": " + e.getMessage());
		}
		return false;
	}

	// ---------------------------------------------------------------
	// VALORACIONES
	// ---------------------------------------------------------------

	// guarda la nota; si el usuario ya había valorado esa peli, la cambia
	public static void valorar(Valoracion v) {
		String sqlExiste = "SELECT * FROM valoracion WHERE usuario_id = ? AND pelicula_id = ?";
		String sqlInsert = "INSERT INTO valoracion (usuario_id, pelicula_id, nota, comentario, fecha) "
				+ "VALUES (?, ?, ?, ?, ?)";
		String sqlUpdate = "UPDATE valoracion SET nota = ?, comentario = ?, fecha = ? "
				+ "WHERE usuario_id = ? AND pelicula_id = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstExiste = con.prepareStatement(sqlExiste);
				PreparedStatement pstInsert = con.prepareStatement(sqlInsert);
				PreparedStatement pstUpdate = con.prepareStatement(sqlUpdate)) {
			pstExiste.setInt(1, v.getUsuario().getId());
			pstExiste.setInt(2, v.getPelicula().getId());
			ResultSet rs = pstExiste.executeQuery();
			boolean existe = rs.next();
			rs.close();

			if (existe) {
				pstUpdate.setInt(1, v.getNota());
				pstUpdate.setString(2, v.getComentario());
				pstUpdate.setString(3, v.getFecha().toString());
				pstUpdate.setInt(4, v.getUsuario().getId());
				pstUpdate.setInt(5, v.getPelicula().getId());
				pstUpdate.executeUpdate();
			} else {
				pstInsert.setInt(1, v.getUsuario().getId());
				pstInsert.setInt(2, v.getPelicula().getId());
				pstInsert.setInt(3, v.getNota());
				pstInsert.setString(4, v.getComentario());
				pstInsert.setString(5, v.getFecha().toString());
				pstInsert.executeUpdate();
			}
		} catch (SQLException e) {
			System.err.println("Error al guardar la valoración: " + e.getMessage());
		}
	}

	// la nota que puso un usuario a una peli (0 si no la ha valorado)
	public static int getNota(Usuario u, Pelicula p) {
		String sql = "SELECT nota FROM valoracion WHERE usuario_id = ? AND pelicula_id = ?";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setInt(1, u.getId());
			pst.setInt(2, p.getId());
			ResultSet rs = pst.executeQuery();
			if (rs.next()) {
				return rs.getInt("nota");
			}
		} catch (SQLException e) {
			System.err.println("Error al leer la nota: " + e.getMessage());
		}
		return 0;
	}

	// ---------------------------------------------------------------
	// TRANSACCIONES (compras y alquileres)
	// ---------------------------------------------------------------

	public static boolean insertarTransaccion(Transaccion t) {
		int dias = 0;
		if (t instanceof Alquiler) {
			dias = ((Alquiler) t).getDias();
		}
		String sql = "INSERT INTO transaccion (usuario_id, pelicula_id, tipo, fecha, importe, dias) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setInt(1, t.getUsuario().getId());
			pst.setInt(2, t.getPelicula().getId());
			pst.setString(3, t.getTipo());
			pst.setString(4, t.getFecha().toString());
			pst.setDouble(5, t.getImporte());
			pst.setInt(6, dias);
			return pst.executeUpdate() == 1;
		} catch (SQLException e) {
			System.err.println("Error al guardar la transacción: " + e.getMessage());
		}
		return false;
	}

	// crea una Compra o un Alquiler con la fila actual del ResultSet
	private static Transaccion crearTransaccion(ResultSet rs, Usuario u, Pelicula p) throws SQLException {
		int id = rs.getInt("id");
		LocalDate fecha = LocalDate.parse(rs.getString("fecha"));
		double importe = rs.getDouble("importe");
		if (rs.getString("tipo").equals("Alquiler")) {
			return new Alquiler(id, u, p, fecha, rs.getInt("dias"), importe);
		}
		return new Compra(id, u, p, fecha, importe);
	}

	// todas las compras y alquileres de un usuario
	public static List<Transaccion> getTransacciones(Usuario u) {
		List<Transaccion> transacciones = new ArrayList<>();
		List<Pelicula> peliculas = getPeliculas();

		String sql = "SELECT * FROM transaccion WHERE usuario_id = ?";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setInt(1, u.getId());
			ResultSet rs = pst.executeQuery();
			while (rs.next()) {
				Pelicula p = buscarPelicula(peliculas, rs.getInt("pelicula_id"));
				transacciones.add(crearTransaccion(rs, u, p));
			}
		} catch (SQLException e) {
			System.err.println("Error al cargar las transacciones: " + e.getMessage());
		}
		return transacciones;
	}

	// "Comprada", "Alquilada" o null si ahora mismo no la puede ver
	public static String comoPuedeVer(Usuario u, Pelicula p) {
		String resultado = null;
		LocalDateTime ahora = LocalDateTime.now();

		String sql = "SELECT * FROM transaccion WHERE usuario_id = ? AND pelicula_id = ?";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setInt(1, u.getId());
			pst.setInt(2, p.getId());
			ResultSet rs = pst.executeQuery();
			while (rs.next()) {
				Transaccion t = crearTransaccion(rs, u, p);
				if (t.permiteVer(ahora)) {
					if (t instanceof Compra) {
						return "Comprada"; // si la ha comprado, da igual que también esté alquilada
					}
					resultado = "Alquilada";
				}
			}
		} catch (SQLException e) {
			System.err.println("Error al comprobar si puede ver la película: " + e.getMessage());
		}
		return resultado;
	}

	public static boolean puedeVer(Usuario u, Pelicula p) {
		return comoPuedeVer(u, p) != null;
	}
	
	
	//Metodo de Eneko, para saber que pelicula es la que mas tiempo lleva en MiLista
	public static Pelicula getPeliculaMasAntigua(Usuario u, TipoLista tipo) {
		String sql = "SELCT pelicula_id FROM entrada_lista "
				+ "WHERE usuario_id = ? AND tipo = ? ORDER BY fecha ASC LIMIT 1";
		try(Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pst = con.prepareStatement(sql)){
			pst.setInt(1, u.getId());
			pst.setString(2, tipo.toString());
			ResultSet rs = pst.executeQuery();
			if(rs.next()) {
				return getPelicula(rs.getInt("pelicula_id"));
			}
		}catch(SQLException e) {
			System.err.println("Error al buscar película más antigua: " + e.getMessage());
		}
		return null;
	}
	
	
	
	

	// ---------------------------------------------------------------
	// PRUEBA: borra la BD, la crea otra vez y enseña lo que hay
	// ---------------------------------------------------------------
	public static void main(String[] args) {
		borrarBD();
		inicializar();
		Usuario u = login("usuario", "1234");
		System.out.println("Login usuario/1234: " + u.getUsername() + ", saldo " + u.getSaldo());
		System.out.println("Películas: " + getPeliculas().size());
		System.out.println("Mi lista: " + getLista(u, TipoLista.GUARDADAS).size());
		System.out.println("Pendientes: " + getLista(u, TipoLista.PENDIENTES).size());
		System.out.println("Vistas: " + getLista(u, TipoLista.VISTAS).size());
		System.out.println("Transacciones: " + getTransacciones(u).size());
		System.out.println("El Padrino: " + comoPuedeVer(u, getPeliculas().get(0)));
	}
}
