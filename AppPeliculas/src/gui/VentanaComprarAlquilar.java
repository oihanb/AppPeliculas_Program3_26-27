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
import javax.swing.JComboBox;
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
import javax.swing.table.TableCellRenderer;

import db.GestorBD;
import domain.Alquiler;
import domain.Compra;
import domain.Pelicula;
import domain.Transaccion;
import domain.Usuario;
import domain.EstadisticasHistorial;

class VentanaComprarAlquilar extends JFrame {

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
	private JComboBox<String> cbFiltroAlquileres;
	private List<Transaccion> ultimasTransacciones = Collections.emptyList();

	private JLabel lblTotalGastado;
	private JLabel lblResumenCompras;
	private JLabel lblResumenAlquileres;
	private JLabel lblAlquileresVigentes;
	private JButton btnDetalleEstadisticas;

	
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
		configurarEstiloTabla(tablaTienda, false);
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
		configurarEstiloTabla(tablaCompras, false);

		JTable tablaAlquileres = new JTable(modeloAlquileres);
		configurarEstiloTabla(tablaAlquileres, true);
		
		tablaAlquileres.getColumnModel().getColumn(5).setCellRenderer(new EstadoAlquilerRenderer());

		cbFiltroAlquileres = new JComboBox<>(new String[] { "Todos", "Vigentes", "Por caducar", "Caducados" });
		cbFiltroAlquileres.addActionListener(e -> refrescarTablaAlquileres());

		JPanel barraFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT));
		barraFiltro.add(new JLabel("Filtrar estado:"));
		barraFiltro.add(cbFiltroAlquileres);

		JPanel panelAlquileres = new JPanel(new BorderLayout());
		panelAlquileres.add(barraFiltro, BorderLayout.NORTH);
		panelAlquileres.add(new JScrollPane(tablaAlquileres), BorderLayout.CENTER);

		pestanasHistorial = new JTabbedPane();
		pestanasHistorial.addTab("Compras", new JScrollPane(tablaCompras));
		pestanasHistorial.addTab("Alquileres", panelAlquileres);

		JPanel panel = new JPanel(new BorderLayout(0, 10));
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		panel.add(pestanasHistorial, BorderLayout.CENTER);
		panel.add(crearPanelEstadisticas(), BorderLayout.SOUTH);
		cargarHistorial();
		return panel;
	}

	private static void configurarEstiloTabla(JTable tabla, boolean tieneColumnaEstado) {
		
		tabla.getTableHeader().setDefaultRenderer(new TableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JLabel l = new JLabel(value == null ? "" : value.toString());
				l.setOpaque(true);
				l.setBackground(Color.DARK_GRAY);
				l.setForeground(Color.WHITE);
				l.setHorizontalAlignment(JLabel.CENTER);
				return l;
			}
		});
		tabla.getTableHeader().setReorderingAllowed(false);

		
		tabla.setRowHeight(25);
		tabla.setDefaultRenderer(Object.class, new TableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JLabel l = new JLabel(value == null ? "" : value.toString());
				l.setOpaque(true);
				l.setBackground(Color.WHITE);
				l.setForeground(Color.BLACK);
				boolean esColumnaEstado = tieneColumnaEstado && column == table.getColumnCount() - 1;
				if (column >= 1 && !esColumnaEstado) {
					l.setHorizontalAlignment(JLabel.CENTER);
				} else if (esColumnaEstado) {
					l.setHorizontalAlignment(JLabel.CENTER);
				}
				if (isSelected) {
					l.setBackground(table.getSelectionBackground());
					l.setForeground(table.getSelectionForeground());
				}
				return l;
			}
		});
	}

	private JPanel crearPanelEstadisticas() {
		JPanel tarjetas = new JPanel(new GridLayout(1, 4, 10, 0));

		lblTotalGastado = crearValorEstadistica();
		lblResumenCompras = crearValorEstadistica();
		lblResumenAlquileres = crearValorEstadistica();
		lblAlquileresVigentes = crearValorEstadistica();

		tarjetas.add(crearTarjetaEstadistica("Total gastado", lblTotalGastado));
		tarjetas.add(crearTarjetaEstadistica("Compras (nº · importe)", lblResumenCompras));
		tarjetas.add(crearTarjetaEstadistica("Alquileres (nº · importe)", lblResumenAlquileres));
		tarjetas.add(crearTarjetaEstadistica("Alquileres vigentes", lblAlquileresVigentes));

		btnDetalleEstadisticas = new JButton("Ver detalle");
		btnDetalleEstadisticas.addActionListener(e -> mostrarDetalleEstadisticas());

		JPanel panelLateralBoton = new JPanel(new BorderLayout());
		panelLateralBoton.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
		panelLateralBoton.add(btnDetalleEstadisticas, BorderLayout.CENTER);

		JPanel panel = new JPanel(new BorderLayout(10, 0));
		panel.add(tarjetas, BorderLayout.CENTER);
		panel.add(panelLateralBoton, BorderLayout.EAST);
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

		List<Transaccion> transacciones = GestorBD.getTransacciones(usuario);
		Collections.sort(transacciones);
		ultimasTransacciones = transacciones;

		int numCompras = 0;
		int numAlquileres = 0;

		for (Transaccion t : transacciones) {
			String importe = String.format("%.2f €", t.getImporte());
			if (t instanceof Alquiler) {
				numAlquileres++;
			} else {
				numCompras++;
				modeloCompras.addRow(new Object[] { t.getPelicula().getTitulo(), t.getFecha(), importe });
			}
		}

		pestanasHistorial.setTitleAt(0, "Compras (" + numCompras + ")");
		pestanasHistorial.setTitleAt(1, "Alquileres (" + numAlquileres + ")");

		EstadisticasHistorial stats = new EstadisticasHistorial(transacciones, LocalDate.now());
		lblTotalGastado.setText(String.format("%.2f €", stats.getTotalGastado()));
		lblResumenCompras.setText(String.format("%d · %.2f €", stats.getNumCompras(), stats.getGastoCompras()));
		lblResumenAlquileres.setText(String.format("%d · %.2f €", stats.getNumAlquileres(), stats.getGastoAlquileres()));
		lblAlquileresVigentes.setText(String.valueOf(stats.getAlquileresVigentes()));

		refrescarTablaAlquileres();
	}

	private void refrescarTablaAlquileres() {
		if (modeloAlquileres == null || cbFiltroAlquileres == null) {
			return;
		}
		modeloAlquileres.setRowCount(0);
		String filtro = (String) cbFiltroAlquileres.getSelectedItem();
		LocalDate hoy = LocalDate.now();

		for (Transaccion t : ultimasTransacciones) {
			if (!(t instanceof Alquiler)) {
				continue;
			}
			Alquiler a = (Alquiler) t;
			Alquiler.Estado estado = a.getEstado(hoy);

			boolean mostrar = switch (filtro) {
				case "Vigentes" -> estado != Alquiler.Estado.CADUCADO;
				case "Por caducar" -> estado == Alquiler.Estado.POR_CADUCAR;
				case "Caducados" -> estado == Alquiler.Estado.CADUCADO;
				default -> true;
			};

			if (mostrar) {
				String importe = String.format("%.2f €", a.getImporte());
				modeloAlquileres.addRow(new Object[] {
						a.getPelicula().getTitulo(),
						a.getFecha(),
						a.getDias(),
						a.getFechaFin().minusDays(1),
						importe,
						a
				});
			}
		}
	}

	private void mostrarDetalleEstadisticas() {
		LocalDate hoy = LocalDate.now();
		EstadisticasHistorial stats = new EstadisticasHistorial(ultimasTransacciones, hoy);

		int activos = 0;
		int porCaducar = 0;
		int caducados = 0;

		for (Transaccion t : ultimasTransacciones) {
			if (t instanceof Alquiler) {
				Alquiler a = (Alquiler) t;
				switch (a.getEstado(hoy)) {
					case ACTIVO -> activos++;
					case POR_CADUCAR -> porCaducar++;
					case CADUCADO -> caducados++;
				}
			}
		}

		String mensaje = String.format(
				"Total de operaciones: %d%n"
				+ "Total gastado: %.2f €%n"
				+ "Gasto medio por operación: %.2f €%n%n"
				+ "Compras: %d (%.2f €)%n"
				+ "Alquileres: %d (%.2f €)%n"
				+ "  · Activos: %d%n"
				+ "  · Por caducar: %d%n"
				+ "  · Caducados: %d",
				stats.getNumTransacciones(),
				stats.getTotalGastado(),
				stats.getGastoMedio(),
				stats.getNumCompras(),
				stats.getGastoCompras(),
				stats.getNumAlquileres(),
				stats.getGastoAlquileres(),
				activos,
				porCaducar,
				caducados
		);

		JOptionPane.showMessageDialog(this, mensaje, "Detalle de historial", JOptionPane.INFORMATION_MESSAGE);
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