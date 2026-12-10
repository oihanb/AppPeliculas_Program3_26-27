package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import domain.Pelicula;
import domain.TipoLista;
import domain.Usuario;
import domain.Valoracion;

public final class EntradaListaDAO {
    public Map<Pelicula, Integer> listar(Usuario usuario, TipoLista tipo) throws SQLException {
        String sql = """
                SELECT p.*, v.nota
                FROM entrada_lista e JOIN pelicula p ON p.id = e.pelicula_id
                LEFT JOIN valoracion v ON v.usuario_id = e.usuario_id AND v.pelicula_id = p.id
                WHERE e.usuario_id = ? AND e.tipo = ?
                ORDER BY e.prioridad, p.titulo COLLATE NOCASE, p.id
                """;
        Map<Pelicula, Integer> peliculas = new LinkedHashMap<>();
        try (Connection con = GestorBD.conectar(); PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, usuario.getId());
            pst.setString(2, tipo.name());
            try (ResultSet filas = pst.executeQuery()) {
                while (filas.next()) {
                    Number nota = (Number) filas.getObject("nota");
                    peliculas.put(PeliculaDAO.leerPelicula(filas), nota == null ? null : nota.intValue());
                }
            }
        }
        return peliculas;
    }

    public boolean agregar(Usuario usuario, Pelicula pelicula, TipoLista tipo) throws SQLException {
        try (Connection con = GestorBD.conectar()) {
            return agregar(con, usuario, pelicula, tipo);
        }
    }

    public Map<Pelicula, Integer> listarPendientes(Usuario usuario) throws SQLException {
        String sql = """
                SELECT p.*, e.prioridad
                FROM entrada_lista e JOIN pelicula p ON p.id = e.pelicula_id
                WHERE e.usuario_id = ? AND e.tipo = 'PENDIENTES'
                ORDER BY e.prioridad, p.titulo COLLATE NOCASE, p.id
                """;
        Map<Pelicula, Integer> pendientes = new LinkedHashMap<>();
        try (Connection con = GestorBD.conectar(); PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, usuario.getId());
            try (ResultSet filas = pst.executeQuery()) {
                while (filas.next()) {
                    pendientes.put(PeliculaDAO.leerPelicula(filas), filas.getInt("prioridad"));
                }
            }
        }
        return pendientes;
    }

    public boolean cambiarPrioridad(Usuario usuario, Pelicula pelicula, int prioridad) throws SQLException {
        if (prioridad < 1 || prioridad > 3) {
            throw new IllegalArgumentException("La prioridad debe estar entre 1 y 3.");
        }
        String sql = """
                UPDATE entrada_lista SET prioridad = ?
                WHERE usuario_id = ? AND pelicula_id = ? AND tipo = 'PENDIENTES'
                """;
        try (Connection con = GestorBD.conectar(); PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, prioridad);
            pst.setInt(2, usuario.getId());
            pst.setInt(3, pelicula.getId());
            return pst.executeUpdate() == 1;
        }
    }

    public boolean quitar(Usuario usuario, Pelicula pelicula, TipoLista tipo) throws SQLException {
        try (Connection con = GestorBD.conectar()) {
            return quitar(con, usuario, pelicula, tipo);
        }
    }

    public void moverAPendientes(Usuario usuario, Pelicula pelicula) throws SQLException {
        mover(usuario, pelicula, TipoLista.GUARDADAS, TipoLista.PENDIENTES, null);
    }

    public void marcarVista(Usuario usuario, Pelicula pelicula, int nota) throws SQLException {
        Valoracion valoracion = new Valoracion(nota, "", LocalDate.now(), usuario, pelicula);
        mover(usuario, pelicula, TipoLista.PENDIENTES, TipoLista.VISTAS, valoracion);
    }

    private void mover(Usuario usuario, Pelicula pelicula, TipoLista origen, TipoLista destino,
            Valoracion valoracion) throws SQLException {
        try (Connection con = GestorBD.conectar()) {
            con.setAutoCommit(false);
            try {
                if (!quitar(con, usuario, pelicula, origen)) {
                    throw new SQLException("La película ya no está en la lista de origen.");
                }
                agregar(con, usuario, pelicula, destino);
                if (valoracion != null) {
                    guardarValoracion(con, valoracion);
                }
                con.commit();
            } catch (SQLException ex) {
                try {
                    con.rollback();
                } catch (SQLException exRollback) {
                    ex.addSuppressed(exRollback);
                }
                throw ex;
            }
        }
    }

    private boolean agregar(Connection con, Usuario usuario, Pelicula pelicula, TipoLista tipo) throws SQLException {
        String sql = """
                INSERT INTO entrada_lista (usuario_id, pelicula_id, tipo, fecha_anadida)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (usuario_id, pelicula_id, tipo) DO NOTHING
                """;
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, usuario.getId());
            pst.setInt(2, pelicula.getId());
            pst.setString(3, tipo.name());
            pst.setString(4, LocalDate.now().toString());
            return pst.executeUpdate() == 1;
        }
    }

    private boolean quitar(Connection con, Usuario usuario, Pelicula pelicula, TipoLista tipo) throws SQLException {
        String sql = "DELETE FROM entrada_lista WHERE usuario_id = ? AND pelicula_id = ? AND tipo = ?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, usuario.getId());
            pst.setInt(2, pelicula.getId());
            pst.setString(3, tipo.name());
            return pst.executeUpdate() == 1;
        }
    }

    private void guardarValoracion(Connection con, Valoracion valoracion) throws SQLException {
        String sql = """
                INSERT INTO valoracion (usuario_id, pelicula_id, nota, comentario, fecha)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (usuario_id, pelicula_id)
                DO UPDATE SET nota = excluded.nota, comentario = excluded.comentario, fecha = excluded.fecha
                """;
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, valoracion.getUsuario().getId());
            pst.setInt(2, valoracion.getPelicula().getId());
            pst.setInt(3, valoracion.getNota());
            pst.setString(4, valoracion.getComentario());
            pst.setString(5, valoracion.getFecha().toString());
            pst.executeUpdate();
        }
    }
}
