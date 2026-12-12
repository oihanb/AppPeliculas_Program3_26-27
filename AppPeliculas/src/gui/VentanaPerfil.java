package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import db.GestorBD;
import db.GestorDatos;
import domain.Transaccion;
import domain.Usuario;

public class VentanaPerfil extends JFrame{
	private static final long 	serialVersionUID = 1L;
	
	private Usuario usuario;
	private List<Transaccion> transacciones;
	private DefaultTableModel modelo;
	private VentanaMenuPrincipal menu;
		
		public VentanaPerfil(VentanaMenuPrincipal menu) {
			this.menu = menu;
			this.usuario = menu.getUsuario();
			this.transacciones = GestorDatos.getTransacciones(usuario);
			this.transacciones = GestorBD.getTransacciones(usuario);
			// las primeras las mas recientes
			Collections.sort(transacciones);
		
		setTitle("Mi perfil");
		setSize(700, 500);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLayout(new BorderLayout());
		
		JButton btnVolver = new JButton("Volver");
		JPanel panelBoton= new JPanel(new FlowLayout(FlowLayout.LEFT));
		panelBoton.add(btnVolver);
		JPanel panelNorte = new JPanel(new BorderLayout());
		panelNorte.add(panelBoton, BorderLayout.NORTH);
		panelNorte.add(crearPanelDatos(), BorderLayout.CENTER);
		add(panelNorte, BorderLayout.NORTH);
		add(tablaPeli(), BorderLayout.CENTER);
		add(panelEstadistica(), BorderLayout.SOUTH);
		
		
		btnVolver.addActionListener(e -> {
			menu.mostrar();
			dispose();
		});
	}
	
	private JPanel crearPanelDatos() {
		JPanel panel = new JPanel(new GridLayout(4,2,5,5));
		panel.setBorder(BorderFactory.createTitledBorder("Mis datos"));
		
		panel.add(new JLabel("Usuario: "));
		panel.add(new JLabel(usuario.getUsername()));
		
		panel.add(new JLabel("Email: "));
		panel.add(new JLabel(usuario.getEmail()));
		
		panel.add(new JLabel("Fecha de alta: "));
		panel.add(new JLabel(usuario.getFechaAlta().toString()));
		
		panel.add(new JLabel("Saldo: "));
		panel.add(new JLabel(String.format("%.2f €", usuario.getSaldo())));
		
		return panel;
		
	}
	
	private JScrollPane tablaPeli() {
		String[] columna = {"Pelicula", "Tipo", "Fecha", "Importe"};
		modelo = new DefaultTableModel(columna, 0) {
			private static final long serialVersionUID = 1L;
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		
		for(Transaccion t: transacciones) {
			modelo.addRow(new Object[]{
				t.getPelicula().getTitulo(),
				t.getTipo(),
				t.getFecha(),
				String.format("%.2f €",t.getImporte())
			});
		}
		JTable tabla = new JTable(modelo);
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		return new JScrollPane(tabla);
	}
	
	private JPanel panelEstadistica() {
		int enPos = 0;
		int alqui = 0;
		double total = 0;
		LocalDateTime ahora = LocalDateTime.now();
		JTextArea gastos = new JTextArea(4, 20);
		gastos.setEditable(false);
		
		for(Transaccion t: transacciones) {
			if(t.getTipo().equals("Compra")) {
				enPos++;
			}else if(t.permiteVer(ahora)) {
				alqui++;
			}
			gastos.append(t.getPelicula().getTitulo() + "("+t.getTipo()+ "): "+ String.format("%.2f €", t.getImporte())+ "\n" );
			total += t.getImporte();
		}
		
		JPanel contador = new JPanel(new GridLayout(1,2,10,10));
		contador.add(new JLabel("Peliculas en posesion: " + enPos));
		contador.add((new JLabel("Peliculas alquiladas: "+ alqui)));
		
		JLabel lblTotal = new JLabel(String.format("Total gastado: %.2f €", total));
		
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createTitledBorder("Estadisticas"));
		panel.add(contador, BorderLayout.NORTH);
		panel.add(lblTotal, BorderLayout.SOUTH);
		panel.add(new JScrollPane(gastos), BorderLayout.CENTER);
		
		return panel;
	}
	
	public static void main(String[] args) {
		GestorBD.inicializar();
		Usuario u = GestorBD.login("usuario", "1234");
		VentanaMenuPrincipal menu = new VentanaMenuPrincipal(u);
		menu.setVisible(false);
		new VentanaPerfil(menu).setVisible(true);
	}
}
