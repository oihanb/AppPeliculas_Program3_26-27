package db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class GestorBD {
    private static final Path ARCHIVO = Path.of("resources", "db", "app_peliculas.db");

    private GestorBD() {
    }

    public static Connection conectar() throws SQLException {
        var conexion = DriverManager.getConnection("jdbc:sqlite:" + ARCHIVO.toAbsolutePath());
        try (var sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException error) {
            try {
                conexion.close();
            } catch (SQLException errorCierre) {
                error.addSuppressed(errorCierre);
            }
            throw error;
        }
        return conexion;
    }

    public static void inicializar() throws IOException, SQLException {
        Files.createDirectories(ARCHIVO.getParent());
        try (var conexion = conectar(); var sql = conexion.createStatement()) {
            conexion.setAutoCommit(false);
            try {
                sql.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS usuario (
                        id INTEGER PRIMARY KEY,
                        username TEXT NOT NULL UNIQUE,
                        contrasena_hash TEXT NOT NULL,
                        email TEXT NOT NULL UNIQUE,
                        rol TEXT NOT NULL CHECK (rol IN ('ADMIN', 'USUARIO')),
                        saldo_centimos INTEGER NOT NULL DEFAULT 0 CHECK (saldo_centimos >= 0),
                        fecha_alta TEXT NOT NULL
                    ) STRICT
                    """);
                sql.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS pelicula (
                        id INTEGER PRIMARY KEY,
                        titulo TEXT NOT NULL,
                        director TEXT NOT NULL,
                        anyo INTEGER NOT NULL,
                        duracion_min INTEGER NOT NULL CHECK (duracion_min > 0),
                        genero TEXT NOT NULL,
                        sinopsis TEXT,
                        precio_compra_centimos INTEGER NOT NULL CHECK (precio_compra_centimos >= 0),
                        precio_alquiler_centimos INTEGER NOT NULL CHECK (precio_alquiler_centimos >= 0)
                    ) STRICT
                    """);
                sql.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS entrada_lista (
                        usuario_id INTEGER NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
                        pelicula_id INTEGER NOT NULL REFERENCES pelicula(id) ON DELETE CASCADE,
                        tipo TEXT NOT NULL CHECK (tipo IN ('GUARDADAS', 'PENDIENTES', 'VISTAS')),
                        fecha_anadida TEXT NOT NULL,
                        prioridad INTEGER NOT NULL DEFAULT 2 CHECK (prioridad BETWEEN 1 AND 3),
                        PRIMARY KEY (usuario_id, pelicula_id, tipo)
                    ) STRICT
                    """);
                sql.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS valoracion (
                        usuario_id INTEGER NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
                        pelicula_id INTEGER NOT NULL REFERENCES pelicula(id) ON DELETE CASCADE,
                        nota INTEGER NOT NULL CHECK (nota BETWEEN 1 AND 5),
                        comentario TEXT,
                        fecha TEXT NOT NULL,
                        PRIMARY KEY (usuario_id, pelicula_id)
                    ) STRICT
                    """);
                sql.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS transaccion (
                        id INTEGER PRIMARY KEY,
                        usuario_id INTEGER NOT NULL REFERENCES usuario(id),
                        pelicula_id INTEGER NOT NULL REFERENCES pelicula(id),
                        tipo TEXT NOT NULL CHECK (tipo IN ('COMPRA', 'ALQUILER')),
                        fecha TEXT NOT NULL,
                        importe_centimos INTEGER NOT NULL CHECK (importe_centimos >= 0),
                        dias_alquiler INTEGER,
                        CHECK (
                            (tipo = 'COMPRA' AND dias_alquiler IS NULL)
                            OR (tipo = 'ALQUILER' AND dias_alquiler IS NOT NULL AND dias_alquiler BETWEEN 1 AND 7)
                        )
                    ) STRICT
                    """);
                int version;
                try (var resultado = sql.executeQuery("PRAGMA user_version")) {
                    if (!resultado.next()) {
                        throw new SQLException("No se pudo leer la versión de la base de datos.");
                    }
                    version = resultado.getInt(1);
                }
                if (version == 0) {
                    sql.executeUpdate("""
                        INSERT INTO pelicula (titulo, director, anyo, duracion_min, genero, sinopsis,
                                             precio_compra_centimos, precio_alquiler_centimos)
                        VALUES ('Interestelar', 'Christopher Nolan', 2014, 169, 'CIENCIA_FICCION',
                                'Una expedición busca un nuevo hogar para la humanidad.', 999, 299),
                               ('El viaje de Chihiro', 'Hayao Miyazaki', 2001, 125, 'ANIMACION',
                                'Una niña debe encontrar el camino de vuelta desde el mundo de los espíritus.', 799, 199)
                        """);
                    sql.execute("PRAGMA user_version = 1");
                }
                conexion.commit();
            } catch (SQLException error) {
                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    error.addSuppressed(errorRollback);
                }
                throw error;
            }
        }
    }

    public static void main(String[] args) throws IOException, SQLException {
        inicializar();
    }
}
