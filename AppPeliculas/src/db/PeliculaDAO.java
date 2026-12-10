package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import domain.Genero;
import domain.Pelicula;

public final class PeliculaDAO {
    public Map<Pelicula, Double> listarCatalogo() throws SQLException {
        String sql = """
                SELECT p.*, (SELECT AVG(v.nota) FROM valoracion v WHERE v.pelicula_id = p.id) AS nota
                FROM pelicula p
                ORDER BY p.titulo COLLATE NOCASE, p.id
                """;
        Map<Pelicula, Double> catalogo = new LinkedHashMap<>();
        try (Connection con = GestorBD.conectar();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet filas = pst.executeQuery()) {
            while (filas.next()) {
                Pelicula pelicula = leerPelicula(filas);
                Number nota = (Number) filas.getObject("nota");
                Double notaMedia = null;
                if (nota != null) {
                    notaMedia = nota.doubleValue();
                }
                catalogo.put(pelicula, notaMedia);
            }
        }
        return catalogo;
    }

    static Pelicula leerPelicula(ResultSet filas) throws SQLException {
        return new Pelicula(filas.getInt("id"), filas.getString("titulo"),
                filas.getString("director"), filas.getInt("anyo"), filas.getInt("duracion_min"),
                Genero.valueOf(filas.getString("genero")), filas.getString("sinopsis"),
                filas.getInt("precio_compra_centimos") / 100.0,
                filas.getInt("precio_alquiler_centimos") / 100.0);
    }
}
