package db;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import domain.Rol;
import domain.Usuario;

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

    public Usuario autenticar(String nombre, char[] contrasena) throws SQLException {
        nombre = nombre.trim();
        if (nombre.isEmpty() || contrasena.length == 0) {
            throw new IllegalArgumentException("Introduce el usuario y la contraseña.");
        }
        String sql = """
                SELECT id, username, email, rol, saldo_centimos, fecha_alta, contrasena_hash
                FROM usuario WHERE username = ?
                """;
        try (Connection con = GestorBD.conectar(); PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, nombre);
            try (ResultSet resultado = pst.executeQuery()) {
                if (resultado.next() && verificar(contrasena, resultado.getString("contrasena_hash"))) {
                    return new Usuario(resultado.getInt("id"), resultado.getString("username"),
                            resultado.getString("email"), Rol.valueOf(resultado.getString("rol")),
                            resultado.getLong("saldo_centimos") / 100.0,
                            LocalDate.parse(resultado.getString("fecha_alta")));
                }
            }
        }
        throw new IllegalArgumentException("Usuario o contraseña incorrectos.");
    }

    public double recargarSaldo(Usuario usuario, long centimos) throws SQLException {
        if (centimos <= 0) {
            throw new IllegalArgumentException("La recarga debe ser mayor que cero.");
        }
        String sql = """
                UPDATE usuario SET saldo_centimos = saldo_centimos + ?
                WHERE id = ? AND saldo_centimos <= ?
                RETURNING saldo_centimos
                """;
        try (Connection con = GestorBD.conectar(); PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setLong(1, centimos);
            pst.setInt(2, usuario.getId());
            pst.setLong(3, Long.MAX_VALUE - centimos);
            try (ResultSet resultado = pst.executeQuery()) {
                if (!resultado.next()) {
                    throw new IllegalArgumentException("La cuenta no existe o la recarga supera el saldo máximo.");
                }
                return resultado.getLong("saldo_centimos") / 100.0;
            }
        }
    }

    static String crearHash(char[] contrasena) {
        byte[] sal = new byte[16];
        ALEATORIO.nextBytes(sal);
        Base64.Encoder codificador = Base64.getEncoder();
        return codificador.encodeToString(sal) + ":" +
                codificador.encodeToString(derivar(contrasena, sal));
    }

    private static boolean verificar(char[] contrasena, String valor) {
        String[] partes = valor.split(":", -1);
        if (partes.length != 2) {
            return false;
        }
        Base64.Decoder decodificador = Base64.getDecoder();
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
        PBEKeySpec especificacion = new PBEKeySpec(contrasena, sal, ITERACIONES, 256);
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
