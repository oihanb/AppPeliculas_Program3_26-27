package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTable;

import db.GestorDatos;
import domain.Pelicula;
import domain.TipoLista;
import domain.Usuario;
import domain.Valoracion;

public class VentanaPendientes extends JFrame {
	private static final long serialVersionUID = 1L;

	private VentanaMenuPrincipal menu;
	private Usuario usuario;

	private JPanel pNorte, pSur, pBotones;
	private JButton btnVolver, btnMarcarVista, btnQuitar, btnMaraton;
	private JLabel lblTitulo, lblResumen;

	private ModeloTablaPendientes modelo;
	private JTable tabla;
	private JScrollPane scroll;

	public VentanaPendientes(VentanaMenuPrincipal menu) {
		super();
		this.menu = menu;
		this.usuario = menu.getUsuario();

		setTitle("Pendientes");
		setSize(760, 480);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(EXIT_ON_CLOSE);

		//paneles
		pNorte = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
		pSur = new JPanel(new BorderLayout());
		pSur.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
		pBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		add(pNorte, BorderLayout.NORTH);
		add(pSur, BorderLayout.SOUTH);

		// comps
		btnVolver = new JButton("Volver");
		lblTitulo = new JLabel("Pendientes");
		lblTitulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));

		modelo = new ModeloTablaPendientes(GestorDatos.getLista(usuario, TipoLista.PENDIENTES), usuario);
		tabla = new JTable(modelo);
		scroll = new JScrollPane(tabla);

		lblResumen = new JLabel();
		btnMarcarVista = new JButton("Marcar como vista");
		btnMarcarVista.setBackground(Color.LIGHT_GRAY);
		btnQuitar = new JButton("Quitar");
		btnMaraton = new JButton("Maratón");

		// comp a paneles
		pNorte.add(btnVolver);
		pNorte.add(lblTitulo);
		add(scroll, BorderLayout.CENTER);
		pBotones.add(btnMarcarVista);
		pBotones.add(btnQuitar);
		pBotones.add(btnMaraton);
		pSur.add(lblResumen, BorderLayout.WEST);
		pSur.add(pBotones, BorderLayout.EAST);

		//listeners
		btnVolver.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				menu.mostrar();
				dispose();
			}
		});

		btnMarcarVista.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				int fila = tabla.getSelectedRow();
				if (fila == -1) {
					JOptionPane.showMessageDialog(null, "elige una pelicula de la tabla");
				} else {
					valorar(modelo.getPelicula(fila));
				}
			}
		});

		btnQuitar.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				int fila = tabla.getSelectedRow();
				if (fila == -1) {
					JOptionPane.showMessageDialog(null, "elige una pelicula de la tabla");
				} else {
					GestorDatos.quitarDeLista(usuario, modelo.getPelicula(fila), TipoLista.PENDIENTES);
					recargar();
				}
			}
		});

		// TODO
		// aqui abriremos futura ventana maraton
//		btnMaraton.addActionListener(new ActionListener() {
//
//			@Override
//			public void actionPerformed(ActionEvent e) {
//				
//			}
//		});

		setVisible(true);
	}

	// ventana valorar del 1 al 5
	private void valorar(Pelicula p) {
		JSlider slNota = new JSlider(1, 5, 3);
		slNota.setMajorTickSpacing(1);
		slNota.setPaintLabels(true);
		int opcion = JOptionPane.showConfirmDialog(null, slNota, "Valorar " + p.getTitulo(),
				JOptionPane.OK_CANCEL_OPTION);
		if (opcion == JOptionPane.OK_OPTION) {
			GestorDatos.valorar(new Valoracion(slNota.getValue(), "", LocalDate.now(), usuario, p));
			GestorDatos.quitarDeLista(usuario, p, TipoLista.PENDIENTES);
			GestorDatos.anadirALista(usuario, p, TipoLista.VISTAS);
			recargar();
		}
	}

	// carga el modelo pero con la lista actualizada
	private void recargar() {
		modelo = new ModeloTablaPendientes(GestorDatos.getLista(usuario, TipoLista.PENDIENTES), usuario);
		tabla.setModel(modelo);
	}

	public static void main(String[] args) {
		GestorDatos.cargarDatos();
		Usuario u = GestorDatos.login("usuario", "1234");
		VentanaMenuPrincipal menu = new VentanaMenuPrincipal(u);
		menu.setVisible(false);
		new VentanaPendientes(menu);
	}
}
