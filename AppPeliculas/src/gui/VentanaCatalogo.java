package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import db.EntradaListaDAO;
import db.GestorBD;
import db.PeliculaDAO;
import domain.Genero;
import domain.Pelicula;
import domain.TipoLista;
import domain.Usuario;

public class VentanaCatalogo extends JFrame {
	private static final long serialVersionUID = 1L;
	private static final Color AMARILLO = new Color(255, 241, 181);

	private VentanaMenuPrincipal menu;
	private Usuario usuario;

	private JPanel pNorte, pArriba, pFiltros, pSur;
	private JButton btnVolver, btnVerFicha;
	private JLabel lblTitulo, lblBuscar, lblGenero, lblResumen;
	private JTextField txtBuscar;
	private JComboBox<String> cbGenero;


	private ModeloTablaCatalogo modelo;
	private JTable tabla;
	private JScrollPane scroll;

	public VentanaCatalogo(VentanaMenuPrincipal menu) {
		super();
		this.menu = menu;
		this.usuario = menu.getUsuario();

		setTitle("Catálogo");
		setSize(900, 560);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(EXIT_ON_CLOSE);

		// paneles
		pNorte = new JPanel(new GridLayout(2, 1));
		pArriba = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		pFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		pSur = new JPanel(new BorderLayout());
		pSur.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
		pNorte.add(pArriba);
		pNorte.add(pFiltros);
		add(pNorte, BorderLayout.NORTH);
		add(pSur, BorderLayout.SOUTH);

		// componentes
		btnVolver = new JButton("Volver");
		lblTitulo = new JLabel("Catálogo");
		lblTitulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));

		lblBuscar = new JLabel("Buscar:");
		txtBuscar = new JTextField(20);
		lblGenero = new JLabel("Género:");
		cbGenero = new JComboBox<String>();
		cbGenero.addItem("Todos");
		// metemos todos los generos
		for (Genero g : Genero.values()) { 
			cbGenero.addItem(g.toString());
		}

		modelo = new ModeloTablaCatalogo(Map.of());
		tabla = new JTable(modelo);
		scroll = new JScrollPane(tabla);

		lblResumen = new JLabel("Cargando catálogo…");
		btnVerFicha = new JButton("Ver ficha");
		btnVerFicha.setBackground(AMARILLO);
		btnVerFicha.setEnabled(false);
		JButton btnGuardar = new JButton("Guardar en Mi lista");
		JButton btnPendientes = new JButton("Añadir a Pendientes");
		JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		acciones.add(btnGuardar);
		acciones.add(btnPendientes);
		acciones.add(btnVerFicha);
		btnGuardar.addActionListener(e -> agregarALista(TipoLista.GUARDADAS));
		btnPendientes.addActionListener(e -> agregarALista(TipoLista.PENDIENTES));

		// comp a paneles
		pArriba.add(btnVolver);
		pArriba.add(lblTitulo);
		pFiltros.add(lblBuscar);
		pFiltros.add(txtBuscar);
		pFiltros.add(lblGenero);
		pFiltros.add(cbGenero);
		add(scroll, BorderLayout.CENTER);
		pSur.add(lblResumen, BorderLayout.WEST);
		pSur.add(acciones, BorderLayout.EAST);
		
		//listeners
		btnVolver.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				menu.mostrar();
				dispose();
			}
		});
		btnVerFicha.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int fila = tabla.getSelectedRow();
				if (fila == -1) {
					JOptionPane.showMessageDialog(null, "Selecciona una película de la tabla.");
				} else {
					// cuando la tengamos abriremos la ventana de la ficha de la peli aqui
					Pelicula p = modelo.getPelicula(fila);
					JOptionPane.showMessageDialog(null, p.getTitulo() + " (" + p.getAnyo() + ")\n" 
					+ p.getSinopsis(), "Ficha", JOptionPane.INFORMATION_MESSAGE);
				}
			}
		});

		setVisible(true);
		cargarCatalogo();
	}

	private void agregarALista(TipoLista tipo) {
		int fila = tabla.getSelectedRow();
		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona una película de la tabla.");
			return;
		}
		Pelicula pelicula = modelo.getPelicula(tabla.convertRowIndexToModel(fila));
		try {
			boolean agregada = new EntradaListaDAO().agregar(usuario, pelicula, tipo);
			JOptionPane.showMessageDialog(this,
					agregada ? "Película añadida." : "La película ya está en esa lista.");
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de base de datos", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void cargarCatalogo() {
		Thread hilo = new Thread(() -> {
			Map<Pelicula, Double> peliculas;
			try {
				GestorBD.inicializar();
				peliculas = new PeliculaDAO().listarCatalogo();
			} catch (IOException | SQLException | RuntimeException ex) {
				SwingUtilities.invokeLater(() -> {
					if (isDisplayable()) {
						lblResumen.setText("Catálogo no disponible");
						JOptionPane.showMessageDialog(this, "No se pudo cargar el catálogo. " + ex.getMessage(),
								"Error de base de datos", JOptionPane.ERROR_MESSAGE);
					}
				});
				return;
			}
			SwingUtilities.invokeLater(() -> {
				if (isDisplayable()) {
					modelo = new ModeloTablaCatalogo(peliculas);
					tabla.setModel(modelo);
					lblResumen.setText(peliculas.size() + " películas");
					btnVerFicha.setEnabled(!peliculas.isEmpty());
				}
			});
		}, "carga-catalogo");
		hilo.start();
	}

}
