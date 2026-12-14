package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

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
import javax.swing.table.TableCellRenderer;

import db.GestorBD;
import domain.Genero;
import domain.Pelicula;
import domain.TipoLista;
import domain.Usuario;

public class VentanaCatalogo extends JFrame {
	private static final long serialVersionUID = 1L;

	private VentanaMenuPrincipal menu;
	private Usuario usuario;

	private JPanel pNorte, pArriba, pFiltros, pSur, pBotones;
	private JButton btnVolver, btnVerFicha, btnMiLista, btnPendientes;
	private JLabel lblTitulo, lblBuscar, lblGenero, lblResumen;
	private JTextField txtBuscar;
	private JComboBox<String> cbGenero;

	// attr de la tabla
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
		
		// quitar cuando este listo el filtro
		cbGenero.addItem("Filtro en desarrollo");
		cbGenero.setSelectedItem("Filtro en desarrollo");
		txtBuscar.setText("Filtro en desarrollo");
		
		// metemos todos los generos
		for (Genero g : Genero.values()) { 
			cbGenero.addItem(g.toString());
		}

		List<Pelicula> pelis = GestorBD.getPeliculas();
		modelo = new ModeloTablaCatalogo(pelis);
		tabla = new JTable(modelo);
		scroll = new JScrollPane(tabla);

		lblResumen = new JLabel(pelis.size()+ " películas");
		btnVerFicha = new JButton("Ver ficha");
		btnVerFicha.setBackground(Color.LIGHT_GRAY);
		btnMiLista = new JButton("Guardar Pelicula"); // para meterla en Mi Lista
		btnPendientes = new JButton("Añadir a Pendientes");
		
		pBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
		
		// comp a paneles
		pArriba.add(btnVolver);
		pArriba.add(lblTitulo);
		pFiltros.add(lblBuscar);
		pFiltros.add(txtBuscar);
		pFiltros.add(lblGenero);
		pFiltros.add(cbGenero);
		add(scroll, BorderLayout.CENTER);
		pSur.add(lblResumen, BorderLayout.WEST);
		pBotones.add(btnMiLista);
		pBotones.add(btnPendientes);
		pBotones.add(btnVerFicha);
		pSur.add(pBotones, BorderLayout.EAST);
		
		// renderer de jtable
		// centrar año, duracion, nota / color segun la nota
		tabla.setRowHeight(25);
		tabla.setDefaultRenderer(Object.class, new TableCellRenderer() {
			
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
					int row, int column) {
				// TODO Auto-generated method stub
				JLabel l = new JLabel(value.toString());
				l.setOpaque(true);
				l.setBackground(Color.WHITE);
				if(column >= 2) {
					l.setHorizontalAlignment(JLabel.CENTER);
				}
				if(column == 4) {
					double nota = (double) value;
					// un decimal solo
					l.setText(String.format("%.1f", nota)); 
					if(nota >= 4.5) {
						l.setForeground(Color.GREEN);
					}else if(nota < 3.5) {
						l.setForeground(Color.RED);
					}
				}
				if(isSelected) {
					l.setBackground(table.getSelectionBackground());
				}
				return l;
			}
		});
		
		//renderer de cabecera --> color de fondo y de letra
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
		
		tabla.getTableHeader().setReorderingAllowed(false);;
		
		//listeners
		btnMiLista.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
				anadiraLista(TipoLista.GUARDADAS, "Mi lista");
			}
		});
		
		btnPendientes.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
				anadiraLista(TipoLista.PENDIENTES, "Pendientes");
			}
		});
		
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
					verFicha(modelo.getPelicula(fila));
				}
			}
		});
		
		// doble clic para ver la ficha (de momento datos varios) de una pelicula
		tabla.addMouseListener(new MouseListener() {
			
			@Override
			public void mouseReleased(MouseEvent e) {
				// TODO Auto-generated method stub
			}
			
			@Override
			public void mousePressed(MouseEvent e) {
				// TODO Auto-generated method stub
			}
			
			@Override
			public void mouseExited(MouseEvent e) {
				// TODO Auto-generated method stub	
			}
			
			@Override
			public void mouseEntered(MouseEvent e) {
				// TODO Auto-generated method stub	
			}
			@Override
			public void mouseClicked(MouseEvent e) {
				// TODO Auto-generated method stub
				if(e.getClickCount() == 2) {
					int fila = tabla.rowAtPoint(e.getPoint());
					if(fila != -1) {
						verFicha(modelo.getPelicula(fila));
					}
				}
			}
		});;
		
		cbGenero.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				// filtrar() TODO
			}
		});
		
		txtBuscar.addKeyListener(new KeyListener() {
			
			@Override
			public void keyTyped(KeyEvent e) {				
			}
			
			@Override
			public void keyReleased(KeyEvent e) {
				// para el filtro TODO
				// aqui irá filtrar()
			}
			
			@Override
			public void keyPressed(KeyEvent e) {				
			}
		});
		
		setVisible(true);
	}
	
//	private void filtrar() { TODO
//		// logica del filtro para la barra de busqueda y el combobox
//	}
	
	// ficha de las peliculas (en el futuro --> ventana)
	// se puede añadir algun dato mas
	private void verFicha(Pelicula p) {
		String s = p.getTitulo() + " "+ p.getAnyo()+ "\n"
				+ "Director: "+ p.getDirector()+ "\n"
				+ "Genero: "+ p.getGenero()+ "\n"
				+ "Duración: "+ p.getDuracionTexto()+ "\n"
				+ p.getSinopsis()+ "\n";
		JOptionPane.showMessageDialog(null, s, "FICHA", JOptionPane.INFORMATION_MESSAGE);
	}
	
	// metodo para guardar la peli que se seleccione a la bd
	private void anadiraLista (TipoLista tipo, String nomLista) {
		int fila = tabla.getSelectedRow();
		if(fila == -1) {
			JOptionPane.showMessageDialog(null, "elige una pelicula");
			return; // si no, pillaba getPelicula(-1)
		}
		Pelicula p = modelo.getPelicula(fila);
		if(GestorBD.anadirALista(usuario, p, tipo)) {
			JOptionPane.showMessageDialog(null, p.getTitulo()+ " pelicula añadida a "+ nomLista);
		}else {
			JOptionPane.showMessageDialog(null, p.getTitulo()+ " esta pelicula ya estaba en "+ nomLista);

		}
	}

	public static void main(String[] args) {
		GestorBD.inicializar();
		Usuario u = GestorBD.login("usuario", "1234");
		VentanaMenuPrincipal menu = new VentanaMenuPrincipal(u);
		menu.setVisible(false);
		new VentanaCatalogo(menu);
	}
}
