package db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class GestorBD {
    private static final Path ARCHIVO = Path.of("resources", "db", "app_peliculas.db");

    private GestorBD() {
    }

    public static Connection conectar() throws SQLException {
        Connection con = DriverManager.getConnection("jdbc:sqlite:" + ARCHIVO.toAbsolutePath());
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException error) {
            try {
                con.close();
            } catch (SQLException errorCierre) {
                error.addSuppressed(errorCierre);
            }
            throw error;
        }
        return con;
    }

    public static void inicializar() throws IOException, SQLException {
        Files.createDirectories(ARCHIVO.getParent());
        try (Connection con = conectar(); Statement st = con.createStatement()) {
            con.setAutoCommit(false);
            try {
                st.executeUpdate("""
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
                st.executeUpdate("""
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
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS entrada_lista (
                        usuario_id INTEGER NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
                        pelicula_id INTEGER NOT NULL REFERENCES pelicula(id) ON DELETE CASCADE,
                        tipo TEXT NOT NULL CHECK (tipo IN ('GUARDADAS', 'PENDIENTES', 'VISTAS')),
                        fecha_anadida TEXT NOT NULL,
                        prioridad INTEGER NOT NULL DEFAULT 2 CHECK (prioridad BETWEEN 1 AND 3),
                        PRIMARY KEY (usuario_id, pelicula_id, tipo)
                    ) STRICT
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS valoracion (
                        usuario_id INTEGER NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
                        pelicula_id INTEGER NOT NULL REFERENCES pelicula(id) ON DELETE CASCADE,
                        nota INTEGER NOT NULL CHECK (nota BETWEEN 1 AND 5),
                        comentario TEXT,
                        fecha TEXT NOT NULL,
                        PRIMARY KEY (usuario_id, pelicula_id)
                    ) STRICT
                    """);
                st.executeUpdate("""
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
                try (ResultSet resultado = st.executeQuery("PRAGMA user_version")) {
                    if (!resultado.next()) {
                        throw new SQLException("No se pudo leer la versión de la base de datos.");
                    }
                    version = resultado.getInt(1);

                }
                if (version < 2) {
                    ImportadorCSV.importar(con);
                    st.execute("PRAGMA user_version = 2");
                }


                con.commit();
            } catch (SQLException | IOException error) {
                try {
                    con.rollback();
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
