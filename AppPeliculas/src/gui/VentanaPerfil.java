package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import db.GestorBD;
import domain.Alquiler;
import domain.Genero;
import domain.TipoLista;
import domain.Transaccion;
import domain.Usuario;

public class VentanaPerfil extends JFrame{
	private static final long 	serialVersionUID = 1L;
	
	private Usuario usuario;
	private List<Transaccion> transacciones;
	private DefaultTableModel modelo;
	private JLabel lblSaldo;
	private JLabel lblFoto;
	private VentanaMenuPrincipal menu;
		
		public VentanaPerfil(VentanaMenuPrincipal menu) {
			this.menu = menu;
			this.usuario = menu.getUsuario();
			this.transacciones = GestorBD.getTransacciones(usuario);
			// las primeras las mas recientes
			Collections.sort(transacciones);
		
		setTitle("Mi perfil");
		setSize(900, 560);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLayout(new BorderLayout());
		
		JButton btnVolver = new JButton("Volver");
		JLabel lblTitulo = new JLabel("Mi perfil");
		lblTitulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
		
		JButton btnRecargar = new JButton("Recargar saldo");

		// Volver y título
		JPanel panelIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		panelIzq.add(btnVolver);
		panelIzq.add(lblTitulo);

		//Recargar saldo
		JPanel panelDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
		panelDer.add(btnRecargar);

		// barra superior con las dos zonas
		JPanel pArriba = new JPanel(new BorderLayout());
		pArriba.add(panelIzq, BorderLayout.WEST);
		pArriba.add(panelDer, BorderLayout.EAST);

		// foto
		lblFoto = new JLabel("Sin foto", SwingConstants.CENTER);
		Dimension tam = new Dimension(140, 140);
		lblFoto.setPreferredSize(tam);
		lblFoto.setMinimumSize(tam);
		lblFoto.setMaximumSize(tam);
		lblFoto.setBorder(BorderFactory.createLineBorder(Color.GRAY));

		JPanel panelFoto = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
		panelFoto.add(lblFoto);

		// datos a la izquierda, foto a la derecha
		JPanel panelDatosFoto = new JPanel(new GridLayout(1, 2, 10, 0));
		panelDatosFoto.add(crearPanelDatos());
		panelDatosFoto.add(panelFoto);

		JPanel panelNorte = new JPanel(new BorderLayout());
		panelNorte.add(pArriba, BorderLayout.NORTH);
		panelNorte.add(panelDatosFoto, BorderLayout.CENTER);
		add(panelNorte, BorderLayout.NORTH);
		
		
		if(transacciones.isEmpty()) {
			JLabel lblVacia = new JLabel("Aún no has comprado ni alquilado ninguna película", SwingConstants.CENTER);
			lblVacia.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 16));
			add(lblVacia, BorderLayout.CENTER);
		}else {
			add(tablaPeli(), BorderLayout.CENTER);
		}
		
		add(panelEstadistica(), BorderLayout.SOUTH);
		
		
		btnVolver.addActionListener(e -> {
			menu.mostrar();
			dispose();
		});
		
		btnRecargar.addActionListener(e -> {
		    String texto = JOptionPane.showInputDialog(this, "¿Cuántos quieres añadir?");
		    if (texto == null) {
		        return;   // ha pulsado Cancelar
		    }
		    try {
		        double cantidad = Double.parseDouble(texto.replace(",", "."));
		        if (cantidad <= 0) {
		            JOptionPane.showMessageDialog(this, "Introduce una cantidad mayor que 0");
		            return;
		        }
		        int opcion = JOptionPane.showConfirmDialog(this,
		        		String.format("¿Añadir %.2f € a tu saldo?", cantidad),
		        		"Confirmar recarga", JOptionPane.YES_NO_OPTION);
		        if(opcion != JOptionPane.YES_OPTION) {
		        	return;
		        }
		        
		        usuario.setSaldo(usuario.getSaldo() + cantidad);
		        GestorBD.actualizarSaldo(usuario);
		        actualizarSaldo();
		    } catch (NumberFormatException ex) {
		        JOptionPane.showMessageDialog(this, "Escribe un número válido");
		    }
		});
		
		Collections.sort(transacciones);
		mostrarFoto();
	}
	
		private JPanel crearPanelDatos() {
		    JPanel panel = new JPanel(new GridLayout(4, 1, 5, 5));
		    panel.setBorder(BorderFactory.createCompoundBorder(
		            BorderFactory.createEmptyBorder(0, 10, 0, 10),
		            BorderFactory.createTitledBorder("Mis datos")));

		    panel.add(new JLabel("Usuario: " + usuario.getUsername()));
		    panel.add(new JLabel("Email: " + usuario.getEmail()));
		    panel.add(new JLabel("Fecha de alta: " + usuario.getFechaAlta()));

		    JPanel filaSaldo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		    filaSaldo.add(new JLabel("Saldo: "));
		    lblSaldo = new JLabel();
		    filaSaldo.add(lblSaldo);
		    panel.add(filaSaldo);
		    actualizarSaldo();

		    return panel;
		}
	
	private void actualizarSaldo() {
		double saldo = usuario.getSaldo();
		lblSaldo.setText(String.format("%.2f €", saldo));
		if(saldo < 5) {
			lblSaldo.setForeground(Color.RED);
		}else if(saldo < 20){
			lblSaldo.setForeground(Color.ORANGE);
		}else {
			lblSaldo.setForeground(Color.GREEN);
		}
	}
	
	private JScrollPane tablaPeli() {
	    String[] columna = {"Película", "Tipo", "Fecha", "Días (Alquiladas)", "Importe"};
	    modelo = new DefaultTableModel(columna, 0) {
	        private static final long serialVersionUID = 1L;
	        public boolean isCellEditable(int row, int column) {
	            return false;
	        }
	    };
	    
	    //Dias del alquiler
	    for (Transaccion t : transacciones) {
	        String dias = "-";
	        if (t instanceof Alquiler) {
	            dias = String.valueOf(((Alquiler) t).getDias());
	        }
	        modelo.addRow(new Object[] {
	            t.getPelicula().getTitulo(),
	            t.getTipo(),
	            t.getFecha(),
	            dias,
	            String.format("%.2f €", t.getImporte())
	        });
	    }

	    JTable tabla = new JTable(modelo);
	    tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

	    //Colores en la columna Tipo
	    tabla.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
	        private static final long serialVersionUID = 1L;

	        @Override
	        public Component getTableCellRendererComponent(JTable table, Object value,
	                boolean isSelected, boolean hasFocus, int row, int column) {
	            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
	            setHorizontalAlignment(SwingConstants.CENTER);

	            if (!isSelected) {
	                if (value.equals("Compra")) {
	                    setForeground(Color.GREEN);
	                } else {
	                    setForeground(Color.BLUE);
	                }
	            }
	            return this;
	        }
	    });

	    JScrollPane scroll = new JScrollPane(tabla);
	    scroll.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
	    return scroll;
	}
	
	private JPanel panelEstadistica() {
		int enPos = 0;
		int alqui = 0;
		HashMap<Genero, Integer> generos = new HashMap<>();
		double gastoCompras = 0;
		double gastoAlquileres = 0;
		int vistas = GestorBD.getLista(usuario, TipoLista.VISTAS).size();
		int pendientes = GestorBD.getLista(usuario, TipoLista.PENDIENTES).size();
		Transaccion masCara = null;
		LocalDateTime ahora = LocalDateTime.now();
		
		for(Transaccion t: transacciones) {
			if(t.getTipo().equals("Compra")) {
				enPos++;
				gastoCompras += t.getImporte();
			}else {
				gastoAlquileres += t.getImporte();
				if(t.permiteVer(ahora)) {
					alqui++;
				}
			}
			if(masCara == null || t.getImporte()> masCara.getImporte()) {
				masCara = t;
			}
			Genero g = t.getPelicula().getGenero();
			if (generos.containsKey(g)) {
			    generos.put(g, generos.get(g) + 1);
			} else {
			    generos.put(g, 1);
			}
		}
		
		double total = gastoAlquileres + gastoCompras;
		
		
		String textCara = "---";
		if(masCara !=null) {
			textCara = masCara.getPelicula().getTitulo() + "("+ String.format("%.2f", masCara.getImporte()) + ")";
		}
		
		
		String textGenero = "---";
		Genero mejor = null;
		int cont = 0;
		for(Genero g:generos.keySet()) {
			if(generos.get(g) > cont) {
				cont = generos.get(g);
				mejor = g;
			}
		}
		if(mejor != null) {
			textGenero = mejor + "("+ cont + ")";
		}
		
		
		String textUltima = "---";
		if(!transacciones.isEmpty()) {
			Transaccion ultima = transacciones.get(0);
			textUltima = ultima.getPelicula().getTitulo() + "(" + ultima.getFecha()+ ")";
		}
		
		
		
		JPanel panel = new JPanel(new GridLayout(5, 2, 10, 5));
		panel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createEmptyBorder(5, 10, 10, 10),
				BorderFactory.createTitledBorder("Estadísticas")));
		
		JLabel lblPos = new JLabel("Películas en posesión: " + enPos);
		JLabel lblAlq = new JLabel("Peliculas en alquiler: " + alqui);
		JLabel lblGastoCom = new JLabel(String.format("Gastado en compras: %.2f €", gastoCompras));
		JLabel lblGastoAlq = new JLabel(String.format("Gastado en alquileres: %.2f €", gastoAlquileres));
		JLabel lblTotal = new JLabel(String.format("Total gastado: %.2f €", total));
		JLabel lblCara = new JLabel("Película más cara: " + textCara);
		JLabel lblMasGen = new JLabel("Género más comprado: "+ textGenero);
		JLabel lblUltimaOp = new JLabel("Ultima operación: "+ textUltima);
		JLabel lblPeliV = new JLabel("Películas vistas: " + vistas);
		JLabel lblPeliP = new JLabel("Películas pendientes: " + pendientes);
		
		panel.add(lblPos);
		panel.add(lblAlq);
		panel.add(lblGastoCom);
		panel.add(lblGastoAlq);
		panel.add(lblTotal);
		panel.add(lblCara);
		panel.add(lblMasGen);
		panel.add(lblUltimaOp);
		panel.add(lblPeliV);
		panel.add(lblPeliP);
		return panel;
	}
	
	private ImageIcon cargarFoto() {
	    File f = new File("resources/img/usuarios/" + usuario.getUsername() + ".jpg");
	    if (!f.exists()) {
	        return null;
	    }
	    Image img = new ImageIcon(f.getPath()).getImage()
	            .getScaledInstance(138, 138, Image.SCALE_SMOOTH);
	    return new ImageIcon(img);
	}

	private void mostrarFoto() {
	    ImageIcon icono = cargarFoto();
	    if (icono == null) {
	        ponerSinFoto();
	    } else {
	        lblFoto.setText("");
	        lblFoto.setIcon(icono);
	    }
	}

	private void ponerSinFoto() {
	    lblFoto.setIcon(null);
	    lblFoto.setText("Sin foto");
	}
	
	public static void main(String[] args) {
		GestorBD.inicializar();
		Usuario u = GestorBD.login("usuario", "1234");
		VentanaMenuPrincipal menu = new VentanaMenuPrincipal(u);
		menu.setVisible(false);
		new VentanaPerfil(menu).setVisible(true);
	}
}
