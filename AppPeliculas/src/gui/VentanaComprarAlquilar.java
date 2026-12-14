package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.Collections;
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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import db.GestorBD;
import domain.Alquiler;
import domain.Compra;
import domain.Pelicula;
import domain.Transaccion;
import domain.Usuario;
import domain.EstadisticasHistorial;

public class VentanaComprarAlquilar extends JFrame {

	private static final long serialVersionUID = 1L;

	private final VentanaMenuPrincipal menu;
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

	private JTabbedPane pestanasHistorial;
	private DefaultTableModel modeloCompras;
	private DefaultTableModel modeloAlquileres;
	
	private JLabel lblTotalGastado;
	private JLabel lblResumenCompras;
	private JLabel lblResumenAlquileres;
	private JLabel lblAlquileresVigentes;

	public VentanaComprarAlquilar(VentanaMenuPrincipal menu) {
		this.menu = menu;
		this.usuario = menu.getUsuario();
		this.peliculas = GestorBD.getPeliculas();

		setTitle("DeustoFlix - Comprar y alquilar");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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
		btnVolver.addActionListener(e -> {
			menu.mostrar(); 
			dispose();
		});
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

		JButton btnRecargar = new JButton("Recargar saldo");
		btnRecargar.addActionListener(e -> recargarSaldo());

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
		filas.add(btnRecargar);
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
		modeloCompras = crearModeloNoEditable(new String[] { "Película", "Fecha", "Importe" });
		modeloAlquileres = crearModeloNoEditable(
				new String[] { "Película", "Fecha", "Días", "Válido hasta", "Importe", "Estado" });

		JTable tablaCompras = new JTable(modeloCompras);
		tablaCompras.setRowHeight(24);

		JTable tablaAlquileres = new JTable(modeloAlquileres);
		tablaAlquileres.setRowHeight(24);
		tablaAlquileres.getColumnModel().getColumn(5).setCellRenderer(new EstadoAlquilerRenderer());

		pestanasHistorial = new JTabbedPane();
		pestanasHistorial.addTab("Compras", new JScrollPane(tablaCompras));
		pestanasHistorial.addTab("Alquileres", new JScrollPane(tablaAlquileres));

		JPanel panel = new JPanel(new BorderLayout(0,10));
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		panel.add(pestanasHistorial, BorderLayout.CENTER);
		panel.add(crearPanelEstadisticas(), BorderLayout.SOUTH);
		cargarHistorial();
		return panel;
	}

	private static DefaultTableModel crearModeloNoEditable(String[] columnas) {
		return new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
	}

	private void cargarHistorial() {
		modeloCompras.setRowCount(0);
		modeloAlquileres.setRowCount(0);

		List<Transaccion> transacciones = GestorBD.getTransacciones(usuario);
		Collections.sort(transacciones);
		for (Transaccion t : transacciones) {
			String importe = String.format("%.2f €", t.getImporte());
			if (t instanceof Alquiler) {
				Alquiler a = (Alquiler) t;
				
				modeloAlquileres.addRow(new Object[] { a.getPelicula().getTitulo(), a.getFecha(), a.getDias(),
						a.getFechaFin().minusDays(1), importe, a });
			} else {
				modeloCompras.addRow(new Object[] { t.getPelicula().getTitulo(), t.getFecha(), importe });
			}
		}

		pestanasHistorial.setTitleAt(0, "Compras (" + modeloCompras.getRowCount() + ")");
		pestanasHistorial.setTitleAt(1, "Alquileres (" + modeloAlquileres.getRowCount() + ")");
		
		EstadisticasHistorial stats = new EstadisticasHistorial(transacciones, LocalDate.now());
		lblTotalGastado.setText(String.format("%.2f €", stats.getTotalGastado()));
		lblResumenCompras.setText(String.format("%d · %.2f €", stats.getNumCompras(), stats.getGastoCompras()));
		lblResumenAlquileres.setText(String.format("%d · %.2f €", stats.getNumAlquileres(), stats.getGastoAlquileres()));
		lblAlquileresVigentes.setText(String.valueOf(stats.getAlquileresVigentes()));
	}

	

	private Pelicula getPeliculaSeleccionada() {
		int fila = tablaTienda.getSelectedRow();
		return fila < 0 ? null : peliculas.get(tablaTienda.convertRowIndexToModel(fila));
	}

	private void actualizarSaldo() {
		lblSaldo.setText(String.format("Saldo: %.2f €", usuario.getSaldo()));
	}

	
	private void recargarSaldo() {
		String texto = JOptionPane.showInputDialog(this, "¿Cuántos euros quieres añadir al saldo?", "Recargar saldo",
				JOptionPane.QUESTION_MESSAGE);
		if (texto == null) {
			return; 
		}
		try {
			double cantidad = Double.parseDouble(texto.trim().replace(',', '.')); // admite 12,50 y 12.50
			usuario.recargar(cantidad);
			GestorBD.actualizarSaldo(usuario);
			actualizarSaldo();
			JOptionPane.showMessageDialog(this,
					"Saldo recargado. Saldo actual: " + String.format("%.2f €", usuario.getSaldo()));
		} catch (NumberFormatException ex) { 
			JOptionPane.showMessageDialog(this, "Escribe una cantidad válida, por ejemplo 10 o 12,50.",
					"Cantidad no válida", JOptionPane.WARNING_MESSAGE);
		} catch (IllegalArgumentException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Cantidad no válida", JOptionPane.WARNING_MESSAGE);
		}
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
		Pelicula pelicula = getPeliculaSeleccionada();
		if (pelicula == null) {
			JOptionPane.showMessageDialog(this, "Selecciona una película.");
			return;
		}
		boolean alquilar = rbAlquilar.isSelected();
		int dias = (int) spDias.getValue();
		double total = calcularTotal(pelicula, alquilar, dias);

		if (!alquilar && "Comprada".equals(GestorBD.comoPuedeVer(usuario, pelicula))) {
			JOptionPane.showMessageDialog(this, "Ya tienes comprada esta película.");
			return;
		}
		if (usuario.getSaldo() < total) {
			JOptionPane.showMessageDialog(this, "No tienes saldo suficiente. Puedes recargarlo con «Recargar saldo».",
					"Saldo insuficiente", JOptionPane.WARNING_MESSAGE);
			return;
		}

		String accion = alquilar ? "Alquilar " + dias + " días" : "Comprar";
		int opcion = JOptionPane.showConfirmDialog(this,
				accion + " \"" + pelicula.getTitulo() + "\" por " + String.format("%.2f €", total) + "?",
				"Confirmar", JOptionPane.YES_NO_OPTION);
		if (opcion != JOptionPane.YES_OPTION) {
			return;
		}

		
		Transaccion t;
		if (alquilar) {
			t = new Alquiler(0, usuario, pelicula, LocalDate.now(), dias, total);
		} else {
			t = new Compra(0, usuario, pelicula, LocalDate.now(), total);
		}
		if (!GestorBD.insertarTransaccion(t)) {
			JOptionPane.showMessageDialog(this, "No se pudo guardar la operación en la base de datos.", "Error",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		usuario.pagar(total); 
		GestorBD.actualizarSaldo(usuario);
		actualizarSaldo();
		cargarHistorial();
		JOptionPane.showMessageDialog(this, "Operación realizada. Saldo: " + String.format("%.2f €", usuario.getSaldo()));
	}
	
	private JPanel crearPanelEstadisticas() {
		JPanel panel = new JPanel(new GridLayout(1, 4, 10, 0));

		lblTotalGastado = crearValorEstadistica();
		lblResumenCompras = crearValorEstadistica();
		lblResumenAlquileres = crearValorEstadistica();
		lblAlquileresVigentes = crearValorEstadistica();

		panel.add(crearTarjetaEstadistica("Total gastado", lblTotalGastado));
		panel.add(crearTarjetaEstadistica("Compras (nº · importe)", lblResumenCompras));
		panel.add(crearTarjetaEstadistica("Alquileres (nº · importe)", lblResumenAlquileres));
		panel.add(crearTarjetaEstadistica("Alquileres vigentes", lblAlquileresVigentes));

		return panel;
	}
	
	private static JLabel crearValorEstadistica() {
		JLabel lbl = new JLabel("-", JLabel.CENTER);
		lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 15.0f));
		return lbl;
	}
	
	private static JPanel crearTarjetaEstadistica(String titulo, JLabel lblValor) {
		JPanel tarjeta = new JPanel(new BorderLayout());
		tarjeta.setBorder(BorderFactory.createTitledBorder(titulo));
		tarjeta.add(lblValor, BorderLayout.CENTER);
		return tarjeta;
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

	

	
	private static class EstadoAlquilerRenderer extends DefaultTableCellRenderer {
		private static final long serialVersionUID = 1L;
		private static final Color VERDE = new Color(198, 239, 206);
		private static final Color AMARILLO = new Color(255, 235, 156);
		private static final Color ROJO = new Color(255, 160, 160);

		public EstadoAlquilerRenderer() {
			setHorizontalAlignment(CENTER);
		}

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
				boolean hasFocus, int row, int column) {
			super.getTableCellRendererComponent(table, value, false, false, row, column);

			Alquiler alquiler = (Alquiler) value;
			LocalDate hoy = LocalDate.now();
			int restantes = alquiler.getDiasRestantes(hoy);

			switch (alquiler.getEstado(hoy)) {
			case CADUCADO:
				setText("Caducado");
				setBackground(ROJO);
				break;
			case POR_CADUCAR:
				setText(restantes == 1 ? "Último día" : "Quedan " + restantes + " días");
				setBackground(AMARILLO);
				break;
			default: // ACTIVO
				setText("Quedan " + restantes + " días");
				setBackground(VERDE);
			}
			return this;
		}
	}

	

	public static void main(String[] args) {
		GestorBD.inicializar();
		Usuario u = GestorBD.login("usuario", "1234");
		VentanaMenuPrincipal menu = new VentanaMenuPrincipal(u);
		menu.setVisible(false);
		SwingUtilities.invokeLater(() -> new VentanaComprarAlquilar(menu).setVisible(true));
	}
}