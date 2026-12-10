package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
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

import domain.Alquiler;
import domain.Compra;
import domain.Genero;
import domain.Pelicula;
import domain.Rol;
import domain.Transaccion;
import domain.Usuario;

public class VentanaPerfil extends JFrame{
	private static final long 	serialVersionUID = 1L;
	
	private Usuario usuario;
	private List<Transaccion> transacciones;
	private DefaultTableModel modelo;
	
	
	public VentanaPerfil(Usuario usuario, List<Transaccion> transacciones) {
		this.usuario = usuario;
		this.transacciones = transacciones;
		
		setTitle("Mi perfil");
		setSize(700, 500);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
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
		
		
		btnVolver.addActionListener(e -> dispose());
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
	    Usuario u = new Usuario(1, "eneko", "1234", "eneko@deusto.es",
	            Rol.USUARIO, 25.5, LocalDate.now());

	    Pelicula p1 = new Pelicula(1, "Titanic", "James Cameron", 1997, 195,
	            Genero.DRAMA, "Sinopsis", 9.99, 3.99);
	    Pelicula p2 = new Pelicula(2, "Superbad", "Greg Mottola", 2007, 113,
	            Genero.COMEDIA, "Sinopsis", 7.99, 2.99);
	    Pelicula p3 = new Pelicula(3, "Alien", "Ridley Scott", 1979, 117,
	            Genero.ACCION, "Sinopsis", 8.99, 3.49);

	    List<Transaccion> lista = new ArrayList<>();
	    lista.add(new Compra(1, u, p1, LocalDate.now(), 9.99));
	    lista.add(new Alquiler(2, u, p2, LocalDate.now().minusDays(2), 1, 2.99));
	    lista.add(new Compra(3, u, p3, LocalDate.now().minusDays(5), 8.99));

	    new VentanaPerfil(u, lista).setVisible(true);
	}
}
