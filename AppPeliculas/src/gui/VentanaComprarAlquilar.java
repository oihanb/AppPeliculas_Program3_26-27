package gui;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;

import domain.Alquiler;
import domain.Genero;
import domain.Pelicula;
import domain.Rol;
import domain.Usuario;

public class VentanaComprarAlquilar extends JFrame {

	private static final long serialVersionUID = 1L;

	private final Usuario usuario;
	private final List<Pelicula> peliculas;

	private JTable tablaTienda;
	private JLabel lblPeliculaSel;
	private JLabel lblSaldo;
	private JRadioButton rbComprar;
	private JRadioButton rbAlquilar;
	private JSpinner spDias;
	private JLabel lblTotal;
	private JButton btnConfirmar;

	public VentanaComprarAlquilar(Usuario usuario, List<Pelicula> peliculas) {
		this.usuario = usuario;
		this.peliculas = peliculas;

		setTitle("DeustoFlix - Comprar y alquilar");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 
		setLayout(new BorderLayout());

		add(crearPanelSuperior(), BorderLayout.NORTH);

		JTabbedPane pestanas = new JTabbedPane();
		pestanas.addTab("Tienda", crearPanelTienda());
		pestanas.addTab("Historial", crearPanelHistorial());
		add(pestanas, BorderLayout.CENTER);

		actualizarSaldo();
		actualizarTotal();

		setSize(900, 500);
		setLocationRelativeTo(null);
	}



	private JPanel crearPanelSuperior() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		JButton btnVolver = new JButton("< Volver");
		btnVolver.addActionListener(e -> dispose()); 
		panel.add(btnVolver);
		return panel;
	}

	private JPanel crearPanelTienda() {
		JPanel panel = new JPanel(new BorderLayout(10, 10));
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		tablaTienda = new JTable(new TiendaModel(peliculas));
		tablaTienda.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaTienda.setRowHeight(24);
		tablaTienda.getTableHeader().setReorderingAllowed(false);
		tablaTienda.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				actualizarTotal();
			}
		});
		panel.add(new JScrollPane(tablaTienda), BorderLayout.CENTER);
		panel.add(crearPanelCompra(), BorderLayout.EAST);
		return panel;
	}

	
	private JPanel crearPanelCompra() {
		lblPeliculaSel = new JLabel();
		lblPeliculaSel.setFont(lblPeliculaSel.getFont().deriveFont(Font.BOLD, 14.0f));
		lblSaldo = new JLabel();

		rbComprar = new JRadioButton("Comprar", true);
		rbAlquilar = new JRadioButton("Alquilar");
		ButtonGroup grupo = new ButtonGroup();
		grupo.add(rbComprar);
		grupo.add(rbAlquilar);
		rbComprar.addActionListener(e -> actualizarTotal());
		rbAlquilar.addActionListener(e -> actualizarTotal());

		spDias = new JSpinner(new SpinnerNumberModel(Alquiler.DIAS_MIN, Alquiler.DIAS_MIN, Alquiler.DIAS_MAX, 1));
		spDias.addChangeListener(e -> actualizarTotal());
		JPanel panelDias = new JPanel(new FlowLayout(FlowLayout.LEFT));
		panelDias.add(new JLabel("Días:"));
		panelDias.add(spDias);

		lblTotal = new JLabel();
		lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 16.0f));

		btnConfirmar = new JButton("Confirmar");
		btnConfirmar.addActionListener(e -> confirmar());

		JPanel filas = new JPanel(new GridLayout(0, 1, 0, 8));
		filas.add(lblPeliculaSel);
		filas.add(lblSaldo);
		filas.add(rbComprar);
		filas.add(rbAlquilar);
		filas.add(panelDias);
		filas.add(lblTotal);
		filas.add(btnConfirmar);

		JPanel panel = new JPanel(new BorderLayout());
		panel.add(filas, BorderLayout.NORTH); 
		panel.setPreferredSize(new Dimension(260, 0));
		return panel;
	}

	private JPanel crearPanelHistorial() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.add(new JLabel("Historial (pendiente)", JLabel.CENTER), BorderLayout.CENTER);
		return panel;
	}



	private Pelicula getPeliculaSeleccionada() {
		int fila = tablaTienda.getSelectedRow();
		return fila < 0 ? null : peliculas.get(tablaTienda.convertRowIndexToModel(fila));
	}

	private void actualizarSaldo() {
		lblSaldo.setText(String.format("Saldo: %.2f €", usuario.getSaldo()));
	}

	
	private void actualizarTotal() {
		Pelicula pelicula = getPeliculaSeleccionada();
		boolean alquilar = rbAlquilar.isSelected();

		spDias.setEnabled(alquilar && pelicula != null);
		btnConfirmar.setEnabled(pelicula != null);

		if (pelicula == null) {
			lblPeliculaSel.setText("Selecciona una película");
			lblTotal.setText("Total: -");
			return;
		}
		lblPeliculaSel.setText(pelicula.toString());
		lblTotal.setText(String.format("Total: %.2f €", calcularTotal(pelicula, alquilar, (int) spDias.getValue())));
	}

	
	static double calcularTotal(Pelicula pelicula, boolean alquilar, int dias) {
		return alquilar ? Alquiler.calcularImporte(pelicula, dias) : pelicula.getPrecioCompra();
	}

	
	private void confirmar() {
		JOptionPane.showMessageDialog(this, "Pendiente: pagar y guardar la transacción");
	}



	private static class TiendaModel extends AbstractTableModel {
		private static final long serialVersionUID = 1L;
		private static final String[] COLUMNAS = { "Película", "Compra", "Alquiler / día" };

		private final List<Pelicula> peliculas;

		TiendaModel(List<Pelicula> peliculas) {
			this.peliculas = peliculas;
		}

		@Override
		public int getRowCount() {
			return peliculas.size();
		}

		@Override
		public int getColumnCount() {
			return COLUMNAS.length;
		}

		@Override
		public String getColumnName(int column) {
			return COLUMNAS[column];
		}

		@Override
		public boolean isCellEditable(int row, int column) {
			return false;
		}

		@Override
		public Object getValueAt(int row, int column) {
			Pelicula p = peliculas.get(row);
			return switch (column) {
				case 0 -> p.toString();
				case 1 -> String.format("%.2f €", p.getPrecioCompra());
				default -> String.format("%.2f €", p.getPrecioAlquiler());
			};
		}
	}

	

	private static Genero genero(int i) {
		return Genero.values()[i % Genero.values().length]; 
	}

	public static void main(String[] args) {
		List<Pelicula> peliculas = List.of(
				new Pelicula(1, "Alien", "Ridley Scott", 1979, 117, genero(0), "Terror en el espacio", 9.99, 2.99),
				new Pelicula(2, "Matrix", "Wachowski", 1999, 136, genero(1), "La realidad es una simulación", 12.99, 3.49),
				new Pelicula(3, "Amélie", "Jean-Pierre Jeunet", 2001, 122, genero(2), "Una joven parisina", 8.99, 2.49),
				new Pelicula(4, "Inception", "Christopher Nolan", 2010, 148, genero(0), "Sueños dentro de sueños", 11.99, 3.99),
				new Pelicula(5, "Parásitos", "Bong Joon-ho", 2019, 132, genero(1), "Dos familias", 13.99, 4.49));
		Usuario usuario = new Usuario(1, "javi", "1234", "javi@mail.com", Rol.values()[0], 25.0, LocalDate.now());

		SwingUtilities.invokeLater(() -> new VentanaComprarAlquilar(usuario, peliculas).setVisible(true));
	}
}
