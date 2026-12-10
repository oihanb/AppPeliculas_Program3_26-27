package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTable;

import db.EntradaListaDAO;
import db.TransaccionDAO;
import domain.Pelicula;
import domain.TipoLista;
import domain.Usuario;

public class VentanaPendientes extends JFrame {
	private static final long serialVersionUID = 1L;

	private VentanaMenuPrincipal menu;
	private Usuario usuario;
	private final EntradaListaDAO listas = new EntradaListaDAO();

	private JPanel pNorte, pSur, pBotones;
	private JButton btnVolver, btnMarcarVista, btnQuitar, btnMaraton;
	private JLabel lblTitulo, lblResumen;

	private ModeloTablaPendientes modelo;
	private JTable tabla;
	private JScrollPane scroll;

	public VentanaPendientes(VentanaMenuPrincipal menu) throws SQLException {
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
		btnVolver = new JButton("← Volver");
		lblTitulo = new JLabel("Pendientes");
		lblTitulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));

		modelo = cargarModelo();
		tabla = new JTable(modelo);
		scroll = new JScrollPane(tabla);

		lblResumen = new JLabel();
		btnMarcarVista = new JButton("Marcar como vista");
		btnMarcarVista.setBackground(Color.YELLOW);
		btnQuitar = new JButton("Quitar");
		btnMaraton = new JButton("Maratón");
		JButton btnPrioridad = new JButton("Cambiar prioridad");
		btnPrioridad.addActionListener(e -> cambiarPrioridad());

		// comp a paneles
		pNorte.add(btnVolver);
		pNorte.add(lblTitulo);
		add(scroll, BorderLayout.CENTER);
		pBotones.add(btnMarcarVista);
		pBotones.add(btnQuitar);
		pBotones.add(btnPrioridad);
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
					try {
						listas.quitar(usuario, modelo.getPelicula(fila), TipoLista.PENDIENTES);
						recargar();
					} catch (SQLException ex) {
						mostrarError(ex);
					}
				}
			}
		});

			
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
			try {
				listas.marcarVista(usuario, p, slNota.getValue());
				recargar();
			} catch (SQLException ex) {
				mostrarError(ex);
			}
		}
	}

	// carga el modelo pero con la lista actualizada
	private void recargar() throws SQLException {
		modelo = cargarModelo();
		tabla.setModel(modelo);
	}

	private void cambiarPrioridad() {
		int seleccion = tabla.getSelectedRow();
		if (seleccion == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona una película de la tabla.");
			return;
		}
		int fila = tabla.convertRowIndexToModel(seleccion);
		Pelicula pelicula = modelo.getPelicula(fila);
		String[] opciones = {"1 - Alta", "2 - Media", "3 - Baja"};
		int opcion = JOptionPane.showOptionDialog(this, "Prioridad de " + pelicula.getTitulo(),
				"Cambiar prioridad", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
				null, opciones, opciones[modelo.getPrioridad(fila) - 1]);
		if (opcion == JOptionPane.CLOSED_OPTION) {
			return;
		}
		int prioridad = opcion + 1;
		try {
			if (!listas.cambiarPrioridad(usuario, pelicula, prioridad)) {
				JOptionPane.showMessageDialog(this, "La película ya no está en Pendientes.");
			}
			recargar();
		} catch (SQLException ex) {
			mostrarError(ex);
		}
	}

	private ModeloTablaPendientes cargarModelo() throws SQLException {
		return new ModeloTablaPendientes(listas.listarPendientes(usuario),
				new TransaccionDAO().listar(usuario));
	}

	private void mostrarError(SQLException ex) {
		JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de base de datos", JOptionPane.ERROR_MESSAGE);
	}
}
