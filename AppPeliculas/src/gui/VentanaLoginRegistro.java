package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import domain.Rol;
import domain.Usuario;

public final class VentanaLoginRegistro extends JFrame {
	private static final long serialVersionUID = 1L;
	private static final Color AMARILLO = new Color(255, 241, 181);
	private final transient Map<String, Usuario> cuentasDemo = new HashMap<>();
	private int siguienteId = 1;

	
	
	
	public VentanaLoginRegistro() {
		super("Iniciar sesión");
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setResizable(false);
		mostrarLogin("");
		setLocationRelativeTo(null);
		
	}

	
	private void mostrarLogin(String nombre) {
		JTextField usuario = new JTextField(nombre, 22);
		JPasswordField passw = new JPasswordField(22);
		JButton entrar = crearBoton("Entrar", true);
		JButton registro = new JButton("<html><u>Crear cuenta</u></html>");
		
		
		registro.setForeground(new Color(32, 75, 145));
		registro.setContentAreaFilled(false);
		registro.setBorder(new EmptyBorder(5, 6, 5, 6));
		registro.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		
		entrar.addActionListener(e -> {
			char[] password = passw.getPassword();
			Usuario autenticado;
			
			try {
				autenticado = autenticar(usuario.getText(), new String(password));
			} catch (IllegalArgumentException ex) {
				mostrarError(ex);
				return;
			} finally {
				Arrays.fill(password, '\0');
				passw.setText("");
			}
			
			dispose();
			JOptionPane.showMessageDialog(null, "Sesión iniciada como " + autenticado.getUsername(),
					"AppPeliculas", JOptionPane.INFORMATION_MESSAGE);
		});
		
		registro.addActionListener(e -> mostrarRegistro(usuario.getText()));
		
		JPanel campos = crearCampos();
		
		agregarCampo(campos, "Usuario", usuario);
		agregarCampo(campos, "Contraseña", passw);
		JLabel marca = new JLabel("DEUSTOFLIX", SwingConstants.CENTER);
		marca.setFont(marca.getFont().deriveFont(Font.BOLD | Font.ITALIC, 28f));
		marca.setForeground(new Color(174, 34, 37));
		
		JPanel acciones = panel(new GridLayout(0, 1, 0, 6));
		acciones.add(entrar);
		acciones.add(registro);
		JPanel contenido = crearContenido(campos, acciones);
		contenido.add(marca, BorderLayout.NORTH);
		setContentPane(contenido);
		
		getRootPane().setDefaultButton(entrar);
		pack();
		
	}

	private void mostrarRegistro(String nombre) {
		JDialog dialogo = new JDialog(this, "Crear cuenta", true);
		dialogo.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		dialogo.setResizable(false);
		
		JTextField usuario = new JTextField(nombre, 22);
		JTextField correo = new JTextField(22);
		JPasswordField passw = new JPasswordField(22);
		JPasswordField confirmacion = new JPasswordField(22);
		JButton registrar = crearBoton("Crear", true);
		JButton cancelar = crearBoton("Cancelar", false);
		
		registrar.addActionListener(e -> {
			char[] password = passw.getPassword();
			char[] repetida = confirmacion.getPassword();
			Usuario creado;
			try {
				if (!Arrays.equals(password, repetida)) {
					throw new IllegalArgumentException("Las contraseñas no coinciden.");
				}
				creado = registrar(usuario.getText(), correo.getText(), new String(password));
			} catch (IllegalArgumentException ex) {
				JOptionPane.showMessageDialog(dialogo, ex.getMessage(), "Revisa los datos",
						JOptionPane.WARNING_MESSAGE);
				return;
			} finally {
				Arrays.fill(password, '\0');
				Arrays.fill(repetida, '\0');
				passw.setText("");
				confirmacion.setText("");
			}
			dialogo.dispose();
			mostrarLogin(creado.getUsername());
			JOptionPane.showMessageDialog(this, "Cuenta creada. Ya puedes iniciar sesión.");
		});
		
		cancelar.addActionListener(e -> dialogo.dispose());
		JPanel campos = crearCampos();
		agregarCampo(campos, "Usuario", usuario);
		agregarCampo(campos, "Email", correo);
		agregarCampo(campos, "Contraseña", passw);
		agregarCampo(campos, "Repetir contraseña", confirmacion);
		
		
		JPanel botones = panel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		botones.add(cancelar);
		botones.add(registrar);
		dialogo.setContentPane(crearContenido(campos, botones));
		dialogo.getRootPane().setDefaultButton(registrar);
		dialogo.pack();
		dialogo.setLocationRelativeTo(this);
		dialogo.setVisible(true);
	}

	
	
	private JPanel crearContenido(JPanel campos, JPanel acciones) {
		JPanel contenido = panel(new BorderLayout(0, 16));
		contenido.setBorder(new EmptyBorder(20, 20, 16, 20));
		contenido.add(campos, BorderLayout.CENTER);
		contenido.add(acciones, BorderLayout.SOUTH);
		
		return contenido;
		
	}

	private JPanel crearCampos() {
		return panel(new GridLayout(0, 1, 0, 10));
	}

	private JPanel panel(LayoutManager layout) {
		JPanel panel = new JPanel(layout);
		panel.setBackground(Color.WHITE);
		return panel;
	}

	private JButton crearBoton(String texto, boolean principal) {
		JButton boton = new JButton(texto);
		boton.setBackground(principal ? AMARILLO : Color.WHITE);
		boton.setOpaque(true);
		boton.setContentAreaFilled(true);
		boton.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.GRAY),
				new EmptyBorder(6, 14, 6, 14)));
		return boton;
	}

	private void agregarCampo(JPanel panel, String texto, JTextField campo) {
		JLabel etiqueta = new JLabel(texto);
		etiqueta.setLabelFor(campo);
		JPanel fila = panel(new BorderLayout(0, 4));
		fila.add(etiqueta, BorderLayout.NORTH);
		campo.setPreferredSize(new Dimension(campo.getPreferredSize().width, 28));
		fila.add(campo, BorderLayout.CENTER);
		panel.add(fila);
	}

	private Usuario registrar(String nombre, String correo, String passw) {
		nombre = nombre.trim();
		correo = correo.trim();
		if (!correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
			throw new IllegalArgumentException("Introduce un correo electrónico válido.");
		}
		if (cuentasDemo.containsKey(nombre)) {
			throw new IllegalArgumentException("Ese nombre de usuario ya existe.");
		}
		Usuario usuario = new Usuario(siguienteId, nombre, passw, correo, Rol.USUARIO, 0, LocalDate.now());
		cuentasDemo.put(nombre, usuario);
		siguienteId++;
		
		return usuario;
	}

	
	private Usuario autenticar(String nombre, String passw) {
		if (nombre.isBlank() || passw.isEmpty()) {
			throw new IllegalArgumentException("Introduce el usuario y la contraseña.");
		}
		
		Usuario usuario = cuentasDemo.get(nombre.trim());
		if (usuario == null || !usuario.getContrasena().equals(passw)) {
			throw new IllegalArgumentException("Usuario o contraseña incorrectos.");
		}
		return usuario;
	}

	private void mostrarError(IllegalArgumentException ex) {
		JOptionPane.showMessageDialog(this, ex.getMessage(), "Revisa los datos", JOptionPane.WARNING_MESSAGE);
	}
}
