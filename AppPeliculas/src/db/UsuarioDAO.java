package db;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class UsuarioDAO {
    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final int ITERACIONES = 600_000;

    public String registrar(String nombre, String correo, char[] contrasena) throws SQLException {
        nombre = nombre.trim();
        correo = correo.trim();
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }
        if (!correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("Introduce un correo electrónico válido.");
        }
        if (contrasena.length < 4) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 4 caracteres.");
        }

        String hash = crearHash(contrasena);
        String sql = """
                INSERT INTO usuario (username, contrasena_hash, email, rol, fecha_alta)
                VALUES (?, ?, ?, 'USUARIO', ?)
                ON CONFLICT DO NOTHING
                """;
        try (Connection con = GestorBD.conectar(); PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, nombre);
            pst.setString(2, hash);
            pst.setString(3, correo);
            pst.setString(4, LocalDate.now().toString());
            if (pst.executeUpdate() == 0) {
                throw new IllegalArgumentException("Ese nombre de usuario o correo ya está registrado.");
            }
        }
        return nombre;
    }

    public String autenticar(String nombre, char[] contrasena) throws SQLException {
        nombre = nombre.trim();
        if (nombre.isEmpty() || contrasena.length == 0) {
            throw new IllegalArgumentException("Introduce el usuario y la contraseña.");
        }
        String sql = "SELECT username, contrasena_hash FROM usuario WHERE username = ?";
        try (Connection con = GestorBD.conectar(); PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, nombre);
            try (var resultado = pst.executeQuery()) {
                if (resultado.next() && verificar(contrasena, resultado.getString("contrasena_hash"))) {
                    return resultado.getString("username");
                }
            }
        }
        throw new IllegalArgumentException("Usuario o contraseña incorrectos.");
    }

    static String crearHash(char[] contrasena) {
        byte[] sal = new byte[16];
        ALEATORIO.nextBytes(sal);
        var codificador = Base64.getEncoder();
        return codificador.encodeToString(sal) + ":" +
                codificador.encodeToString(derivar(contrasena, sal));
    }

    private static boolean verificar(char[] contrasena, String valor) {
        var partes = valor.split(":", -1);
        if (partes.length != 2) {
            return false;
        }
        var decodificador = Base64.getDecoder();
        try {
            byte[] sal = decodificador.decode(partes[0]);
            byte[] hash = decodificador.decode(partes[1]);
            return sal.length == 16 && hash.length == 32 &&
                    MessageDigest.isEqual(hash, derivar(contrasena, sal));
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] derivar(char[] contrasena, byte[] sal) {
        var especificacion = new PBEKeySpec(contrasena, sal, ITERACIONES, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacion).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("No se pudo procesar la contraseña.", ex);
        } finally {
            especificacion.clearPassword();
        }
    }
}
