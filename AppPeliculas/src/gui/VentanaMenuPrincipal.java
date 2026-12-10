package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import domain.Rol;
import domain.Usuario;

public class VentanaMenuPrincipal extends JFrame {
	private static final long serialVersionUID = 1L;

	private Usuario usuario;

	private JPanel pNorte, pCentro, pSur;
	private JLabel lblLogo, lblUsuario;
	private JButton btnCatalogo, btnMiLista, btnPendientes, btnComprar, btnMaraton, btnPerfil, btnCerrarSesion;

	private JMenuBar barraMenu;
	private JMenu menuArchivo;

	public VentanaMenuPrincipal(Usuario usuario) {
		super();
		this.usuario = usuario;

		setTitle("Menú principal");
		setSize(760, 460);
		setLocationRelativeTo(null);
		setResizable(false);
		setDefaultCloseOperation(EXIT_ON_CLOSE);

		// barra de menu
		barraMenu = new JMenuBar();
		menuArchivo = new JMenu("Archivo");
		barraMenu.add(menuArchivo);
		setJMenuBar(barraMenu);

		// paneles
		pNorte = new JPanel(new BorderLayout());
		pNorte.setBackground(Color.WHITE);
		pNorte.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
		pCentro = new JPanel(new GridLayout(2, 3, 15, 15)); // 2x3
		pCentro.setBackground(Color.WHITE);
		pCentro.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
		pSur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		pSur.setBackground(Color.WHITE);
		pSur.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 15));
		add(pNorte, BorderLayout.NORTH);
		add(pCentro, BorderLayout.CENTER);
		add(pSur, BorderLayout.SOUTH);

		// componentes
		lblLogo = new JLabel("DEUSTOFLIX");
		lblLogo.setFont(new Font(Font.SANS_SERIF, Font.BOLD + Font.ITALIC, 28));
		lblLogo.setForeground(Color.RED);
		lblUsuario = new JLabel();
		lblUsuario.setForeground(Color.DARK_GRAY);
		actualizarUsuario();

		btnCatalogo = crearBoton("Catálogo");
		btnMiLista = crearBoton("Mi lista");
		btnPendientes = crearBoton("Pendientes");
		btnComprar = crearBoton("Comprar / alquilar");
		btnMaraton = crearBoton("Maratón");
		btnPerfil = crearBoton("Mi perfil");
		btnCerrarSesion = new JButton("Cerrar sesión");

		// componentes a los paneles
		pNorte.add(lblLogo, BorderLayout.WEST);
		pNorte.add(lblUsuario, BorderLayout.EAST);
		pCentro.add(btnCatalogo);
		pCentro.add(btnMiLista);
		pCentro.add(btnPendientes);
		pCentro.add(btnComprar);
		pCentro.add(btnMaraton);
		pCentro.add(btnPerfil);
		pSur.add(btnCerrarSesion);
		
		// los listeners
		btnCatalogo.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				new VentanaCatalogo(VentanaMenuPrincipal.this);
				setVisible(false);
			}
		});
		btnPendientes.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				new VentanaPendientes(VentanaMenuPrincipal.this);
				setVisible(false);
			}
		});

		btnMiLista.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				
			}
		});
		btnComprar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				
			}
		});
		btnMaraton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				
			}
		});
		btnPerfil.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				
			}
		});
		btnCerrarSesion.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				cerrarSesion();
			}
		});

		// Al pasar el ratón por encima, el botón se pone amarillo
		MouseListener resaltar = new MouseListener() {
			@Override
			public void mouseReleased(MouseEvent e) {
			}
			@Override
			public void mousePressed(MouseEvent e) {
			}
			@Override
			public void mouseExited(MouseEvent e) {
				JButton btn = (JButton) e.getSource();
				btn.setBackground(Color.WHITE);
			}
			@Override
			public void mouseEntered(MouseEvent e) {
				JButton btn = (JButton) e.getSource();
				btn.setBackground(Color.YELLOW);
			}
			@Override
			public void mouseClicked(MouseEvent e) {
			}
		};
		btnCatalogo.addMouseListener(resaltar);
		btnMiLista.addMouseListener(resaltar);
		btnPendientes.addMouseListener(resaltar);
		btnComprar.addMouseListener(resaltar);
		btnMaraton.addMouseListener(resaltar);
		btnPerfil.addMouseListener(resaltar);
		setVisible(true);
	}
	
	private void cerrarSesion() {
		int opcion = JOptionPane.showConfirmDialog(null, "Te vas ya?", "Cerrar sesión", JOptionPane.YES_NO_OPTION);
		if (opcion == 0) {
			dispose();
			// Aqui abriremos luego la de login/reg
			System.exit(0);
		}
	}

	// se llama desde las otras al pulsar volver
	public void mostrar() {
		// por si cambia el saldo
		actualizarUsuario(); 
		setVisible(true);
	}

	// los 6 botones para el menu
	private JButton crearBoton(String texto) {
		JButton btn = new JButton(texto);
		btn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
		btn.setBackground(Color.WHITE);
		btn.setFocusPainted(false);
		btn.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
		return btn;
	}

	// user y saldo arriba a la drch --> pNorte.add(lblUsuario, BorderLayout.EAST);
	private void actualizarUsuario() {
		lblUsuario.setText(usuario.getUsername() + "     Saldo: " + String.format("%.2f €", usuario.getSaldo()));
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public static void main(String[] args) {
		Usuario u = new Usuario(2, "usuario", "1234", "usuario@opendeusto.es", Rol.USUARIO, 25, LocalDate.now());
		new VentanaMenuPrincipal(u);
	}
}
