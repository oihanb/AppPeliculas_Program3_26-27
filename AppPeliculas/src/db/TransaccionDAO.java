package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import domain.Alquiler;
import domain.Compra;
import domain.Pelicula;
import domain.Transaccion;
import domain.Usuario;

public final class TransaccionDAO {
    public double comprar(Usuario usuario, Pelicula pelicula) throws SQLException {
        return registrar(usuario, pelicula, null);
    }

    public double alquilar(Usuario usuario, Pelicula pelicula, int dias) throws SQLException {
        if (dias < Alquiler.DIAS_MIN || dias > Alquiler.DIAS_MAX) {
            throw new IllegalArgumentException("La duración del alquiler debe estar entre 1 y 7 días.");
        }
        return registrar(usuario, pelicula, dias);
    }

    public List<Transaccion> listar(Usuario usuario) throws SQLException {
        String sql = """
                SELECT p.*, t.id AS transaccion_id, t.tipo, t.fecha, t.importe_centimos, t.dias_alquiler
                FROM transaccion t JOIN pelicula p ON p.id = t.pelicula_id
                WHERE t.usuario_id = ? ORDER BY t.fecha DESC, t.id DESC
                """;
        List<Transaccion> historial = new ArrayList<>();
        try (Connection con = GestorBD.conectar(); PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, usuario.getId());
            try (ResultSet filas = pst.executeQuery()) {
                while (filas.next()) {
                    Pelicula pelicula = PeliculaDAO.leerPelicula(filas);
                    int id = filas.getInt("transaccion_id");
                    LocalDate fecha = LocalDate.parse(filas.getString("fecha"));
                    double importe = filas.getLong("importe_centimos") / 100.0;
                    if ("COMPRA".equals(filas.getString("tipo"))) {
                        historial.add(new Compra(id, usuario, pelicula, fecha, importe));
                    } else {
                        historial.add(new Alquiler(id, usuario, pelicula, fecha, filas.getInt("dias_alquiler"), importe));
                    }
                }
            }
        }
        return historial;
    }

    private double registrar(Usuario usuario, Pelicula pelicula, Integer dias) throws SQLException {
        try (Connection con = GestorBD.conectar()) {
            con.setAutoCommit(false);
            try {
                long importe = calcularImporte(con, pelicula.getId(), dias);
                long saldo = descontarSaldo(con, usuario.getId(), pelicula.getId(), importe);
                insertar(con, usuario.getId(), pelicula.getId(), dias, importe);
                con.commit();
                return saldo / 100.0;
            } catch (SQLException | IllegalArgumentException ex) {
                try {
                    con.rollback();
                } catch (SQLException exRollback) {
                    ex.addSuppressed(exRollback);
                }
                throw ex;
            }
        }
    }

    private long calcularImporte(Connection con, int peliculaId, Integer dias) throws SQLException {
        String sql = "SELECT precio_compra_centimos, precio_alquiler_centimos FROM pelicula WHERE id = ?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, peliculaId);
            try (ResultSet fila = pst.executeQuery()) {
                if (!fila.next()) {
                    throw new IllegalArgumentException("La película ya no está disponible.");
                }
                return dias == null ? fila.getLong("precio_compra_centimos")
                        : Math.multiplyExact(fila.getLong("precio_alquiler_centimos"), dias);
            }
        }
    }

    private long descontarSaldo(Connection con, int usuarioId, int peliculaId, long importe) throws SQLException {
        String sql = """
                UPDATE usuario SET saldo_centimos = saldo_centimos - ?
                WHERE id = ? AND saldo_centimos >= ?
                AND NOT EXISTS (
                    SELECT 1 FROM transaccion WHERE usuario_id = usuario.id AND pelicula_id = ? AND tipo = 'COMPRA'
                )
                RETURNING saldo_centimos
                """;
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setLong(1, importe);
            pst.setInt(2, usuarioId);
            pst.setLong(3, importe);
            pst.setInt(4, peliculaId);
            try (ResultSet fila = pst.executeQuery()) {
                if (!fila.next()) {
                    throw new IllegalArgumentException("Comprueba tu saldo y que no hayas comprado ya la película.");
                }
                return fila.getLong("saldo_centimos");
            }
        }
    }

    private void insertar(Connection con, int usuarioId, int peliculaId, Integer dias, long importe)
            throws SQLException {
        String sql = """
                INSERT INTO transaccion (usuario_id, pelicula_id, tipo, fecha, importe_centimos, dias_alquiler)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, usuarioId);
            pst.setInt(2, peliculaId);
            pst.setString(3, dias == null ? "COMPRA" : "ALQUILER");
            pst.setString(4, LocalDate.now().toString());
            pst.setLong(5, importe);
            if (dias == null) {
                pst.setNull(6, Types.INTEGER);
            } else {
                pst.setInt(6, dias);
            }
            pst.executeUpdate();
        }
    }
}
