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
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import db.GestorBD;
import domain.TipoLista;
import domain.Usuario;

public class VentanaMenuPrincipal extends JFrame {
	private static final long serialVersionUID = 1L;

	private Usuario usuario;

	private JPanel pNorte, pCentro, pSur;
	private JLabel lblLogo, lblUsuario;
	private JButton btnCatalogo, btnMiLista, btnPendientes, btnComprar, btnMaraton, btnPerfil, btnCerrarSesion;

	public VentanaMenuPrincipal(Usuario usuario) {
		super();
		this.usuario = usuario;

		setTitle("Menú principal");
		setSize(760, 460);
		setLocationRelativeTo(null);
		setResizable(false);
		setDefaultCloseOperation(EXIT_ON_CLOSE);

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
				// esconde el menu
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
				new VentanaMiLista(usuario, GestorBD.getLista(usuario, TipoLista.GUARDADAS)).setVisible(true);;
			}
		});
		btnComprar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, "la ventana de Comprar y Alquilar pelis todavia está en desarrollo");
				// NOTA: aqui irá la ventana de ComprarAlquilar cuando esté lista TODO
			}
		});
		btnMaraton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, 
				"la ventana donde se gestionarán maratones (recursividad) todavia está en desarrollo");

			}
		});
		btnPerfil.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				new VentanaPerfil(VentanaMenuPrincipal.this).setVisible(true);
				setVisible(false);
			}
		});
		btnCerrarSesion.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				cerrarSesion();
			}
		});

		// pasando por encima se resalta en gris ahora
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
				btn.setBackground(Color.LIGHT_GRAY);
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
			// vuelve a la ventana de login
			new VentanaLoginRegistro().setVisible(true); // igual cambiamos orden login/registro <--> carga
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
		GestorBD.inicializar();
		Usuario u = GestorBD.login("usuario", "1234");
		new VentanaMenuPrincipal(u);
	}
}
