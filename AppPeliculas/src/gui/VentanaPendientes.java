package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.Iterator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

import db.GestorBD;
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

		modelo = new ModeloTablaPendientes(GestorBD.getLista(usuario, TipoLista.PENDIENTES), usuario);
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
		
		//renderer de la tabla
		tabla.setRowHeight(25);
		tabla.setDefaultRenderer(Object.class, new TableCellRenderer() {
			
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
					int row, int column) {
				// TODO Auto-generated method stub
				JLabel l = new JLabel(value.toString());
				l.setOpaque(true);
				l.setBackground(Color.WHITE);
				if(column == 2) {
					l.setHorizontalAlignment(JLabel.CENTER);
					if(value.toString().equals("No")) {
						l.setForeground(Color.RED);
					}else {
						l.setForeground(Color.GREEN);
					}
				}
				if(isSelected) {
					l.setBackground(table.getSelectionBackground());
				}
				return l;
			}
		});
		
		//renderer de cabecera
		tabla.getTableHeader().setDefaultRenderer(new TableCellRenderer() {
			
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
					int row, int column) {
				// TODO Auto-generated method stub
				JLabel l = new JLabel(value.toString());
				l.setOpaque(true);
				l.setBackground(Color.DARK_GRAY);
				l.setForeground(Color.WHITE);
				l.setHorizontalAlignment(JLabel.CENTER);
				return l;
			}
		});
		
		tabla.getTableHeader().setReorderingAllowed(false);
		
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
					GestorBD.quitarDeLista(usuario, modelo.getPelicula(fila), TipoLista.PENDIENTES);
					recargar();
				}
			}
		});

		// TODO maratón
		// de momento solo un aviso
		btnMaraton.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
				JOptionPane.showMessageDialog(null, "la ventana Maratón está en desarrollo");
			}
		});
		
		recuentoPen();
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
			GestorBD.valorar(new Valoracion(slNota.getValue(), "", LocalDate.now(), usuario, p));
			GestorBD.quitarDeLista(usuario, p, TipoLista.PENDIENTES);
			GestorBD.anadirALista(usuario, p, TipoLista.VISTAS);
			recargar();
		}
	}

	// carga el modelo pero con la lista actualizada
	private void recargar() {
		modelo = new ModeloTablaPendientes(GestorBD.getLista(usuario, TipoLista.PENDIENTES), usuario);
		tabla.setModel(modelo);
		recuentoPen();
	}
	
	// nº de pelis pendientes y cuantas se pueden ver
	private void recuentoPen() {
		int total = modelo.getRowCount();
		int disponibles = 0;
		for (int i = 0; i < total; i++) {
			if(GestorBD.puedeVer(usuario, modelo.getPelicula(i))) {
				disponibles++;
			}
		}
		lblResumen.setText(total+ " pendiente, "+ disponibles+ " la(s) puedes ver ya");
	}

	public static void main(String[] args) {
		GestorBD.inicializar();
		Usuario u = GestorBD.login("usuario", "1234");
		VentanaMenuPrincipal menu = new VentanaMenuPrincipal(u);
		menu.setVisible(false);
		new VentanaPendientes(menu);
	}
}
