package db;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import domain.Genero;
import domain.Rol;

final class ImportadorCSV {
    private static final Path DATOS = Path.of("resources", "data");
    private static final String CABECERA_PELICULAS =
            "titulo;director;anyo;duracion;genero;sinopsis;precio_compra;precio_alquiler";
    private static final String CABECERA_USUARIOS = "username;contrasena;email;rol;saldo;fecha_alta";

    private ImportadorCSV() {
    }

    static void importar(Connection con) throws IOException, SQLException {
        importarPeliculas(con);
        importarUsuarios(con);
    }

    private static void importarPeliculas(Connection con) throws IOException, SQLException {
        String sql = """
                INSERT INTO pelicula (titulo, director, anyo, duracion_min, genero, sinopsis,
                                      precio_compra_centimos, precio_alquiler_centimos)
                SELECT ?, ?, ?, ?, ?, ?, ?, ?
                WHERE NOT EXISTS (
                    SELECT 1 FROM pelicula
                    WHERE titulo IN (?, ?) AND director = ? AND anyo = ?
                )
                """;
        Path archivo = DATOS.resolve("peliculas.csv");
        List<String> lineas = leerCSV(archivo, CABECERA_PELICULAS);
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            for (int i = 1; i < lineas.size(); i++) {
                if (lineas.get(i).isBlank()) {
                    continue;
                }
                String[] campos = separar(lineas.get(i), 8, archivo, i);
                try {
                    String titulo = campos[0];
                    String director = campos[1];
                    int anyo = Integer.parseInt(campos[2]);
                    pst.setString(1, titulo);
                    pst.setString(2, director);
                    pst.setInt(3, anyo);
                    pst.setInt(4, Integer.parseInt(campos[3]));
                    pst.setString(5, Genero.valueOf(campos[4]).name());
                    pst.setString(6, campos[5]);
                    pst.setInt(7, centimos(campos[6]));
                    pst.setInt(8, centimos(campos[7]));
                    pst.setString(9, titulo);
                    pst.setString(10, titulo.equals("Interstellar") ? "Interestelar" : titulo);
                    pst.setString(11, director);
                    pst.setInt(12, anyo);
                    pst.executeUpdate();
                } catch (IllegalArgumentException | ArithmeticException | SQLException ex) {
                    throw filaInvalida(archivo, i);
                }

            }
        }
    }

    private static void importarUsuarios(Connection con) throws IOException, SQLException {
        String sql = """
                INSERT INTO usuario (username, contrasena_hash, email, rol, saldo_centimos, fecha_alta)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT DO NOTHING
                """;


        Path archivo = DATOS.resolve("usuarios.csv");
        List<String> lineas = leerCSV(archivo, CABECERA_USUARIOS);
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            for (int i = 1; i < lineas.size(); i++) {
                if (lineas.get(i).isBlank()) {
                    continue;
                }
                String[] campos = separar(lineas.get(i), 6, archivo, i);
                char[] contrasena = campos[1].toCharArray();
                try {
                    pst.setString(1, campos[0].trim());
                    pst.setString(2, UsuarioDAO.crearHash(contrasena));
                    pst.setString(3, campos[2].trim());
                    pst.setString(4, Rol.valueOf(campos[3]).name());
                    pst.setInt(5, centimos(campos[4]));
                    pst.setString(6, LocalDate.parse(campos[5]).toString());
                    pst.executeUpdate();
                } catch (IllegalArgumentException | ArithmeticException |
                         DateTimeException | SQLException ex) {
                    throw filaInvalida(archivo, i);
                } finally {
                    Arrays.fill(contrasena, '\0');
                }
            }
        }
    }



    private static List<String> leerCSV(Path archivo, String cabecera) throws IOException {
        List<String> lineas = Files.readAllLines(archivo);
        if (lineas.isEmpty() || !lineas.get(0).replaceFirst("^\uFEFF", "").equals(cabecera)) {
            throw new IOException("Cabecera incorrecta en " + archivo.getFileName());
        }

        return lineas;
    }

    private static int centimos(String importe) {
        return new BigDecimal(importe).movePointRight(2).intValueExact();
    }

    private static String[] separar(String linea, int cantidad, Path archivo, int indice) throws IOException {

        String[] campos = linea.split(";", -1);
        if (campos.length != cantidad) {
            throw filaInvalida(archivo, indice);
        }
        return campos;
    }

    private static IOException filaInvalida(Path archivo, int indice) {
        return new IOException("No se pudo importar " + archivo.getFileName() + ", línea " + (indice + 1));
    }



}
