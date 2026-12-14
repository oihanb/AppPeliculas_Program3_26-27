package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import java.util.HashMap;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import db.GestorBD;
import domain.Genero;
import domain.Pelicula;
import domain.TipoLista;
import domain.Usuario;

public class VentanaMiLista extends JFrame{
	  private static final long serialVersionUID = 1L;
	  private Usuario usuario;
	  private List<Pelicula> peliculas;
	  private JLabel lblGenero;
	  private JPanel panelCentro;
	  private CardLayout cardLayout;
	  private JLabel lblAntigua;
	  private JLabel lblPoster;
	  private DefaultTableModel modelo;
	  private JTable tabla;
	  private JTextField txtBuscar;
	  private JComboBox<String> cbGenero;
	  private JLabel lblContador;
	  private JLabel lblCorta;
	  private JLabel lblLarga;
	  
	  
	  public VentanaMiLista(Usuario usuario, List<Pelicula> peliculas){
		  this.peliculas = peliculas;
		  this.usuario = usuario;
		  
		  setTitle("Mi lista");
		  setSize(900, 560);
		  setLocationRelativeTo(null);
		  setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		  setLayout(new BorderLayout());
		  
		  JButton btnVolver = new JButton("Volver");
		  JLabel lblTitulo = new JLabel("Mi lista");
		  lblTitulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
		  lblContador = new JLabel("(" + peliculas.size() + ")");
		  lblContador.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
		  JPanel pfiltros = crearFiltros();
		  pfiltros.setAlignmentX(Component.LEFT_ALIGNMENT);
		  JPanel pNorteComp = new JPanel(new BorderLayout());
		  pNorteComp.setBorder(BorderFactory.createEmptyBorder(0,15,0,15));
		  JPanel panelNorte = new JPanel(new  GridLayout(2, 1));
		  JPanel pArriba = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		  pArriba.add(btnVolver);
		  pArriba.add(lblTitulo);
		  pArriba.add(lblContador);
		  panelNorte.add(pArriba);
		  panelNorte.add(pfiltros);
		  pNorteComp.add(panelNorte);
		  pNorteComp.add(leyenda(), BorderLayout.EAST);
		  add(pNorteComp, BorderLayout.NORTH);
		  btnVolver.addActionListener(e -> dispose());
		  
		  lblPoster = new JLabel("Sin imagen", SwingConstants.CENTER);
		  Dimension tam = new Dimension(120, 170);
		  lblPoster.setPreferredSize(tam);
		  lblPoster.setMinimumSize(tam);
		  lblPoster.setMaximumSize(tam);
		  lblPoster.setBorder(BorderFactory.createLineBorder(Color.GRAY));
		  lblPoster.setAlignmentX(Component.LEFT_ALIGNMENT);
		  
		  String[] columnas = {"Título", "Género", "Duración", "Valoración", "Vista"};
		  modelo= new DefaultTableModel(columnas, 0) {
			  private static final long serialVersionUID = 1L;
			  
			  public boolean isCellEditable(int row, int column) {
				  return false;
			  }
			  
			  
			  public Class<?> getColumnClass(int columnIndex){
				  if(columnIndex == 2) {
					  return Integer.class;
				  }
				  if(columnIndex == 3) {
					  return Double.class;
				  }
				  return String.class;
			  }
		  };
		  
		  tabla = new JTable(modelo);
		  tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		  tabla.setAutoCreateRowSorter(true);
		  
		  
		  tabla.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
			    private static final long serialVersionUID = 1L;

			    
			    public Component getTableCellRendererComponent(JTable table, Object value,
			            boolean isSelected, boolean hasFocus, int row, int column) {
			        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

			        int min = (Integer) value;
			        setText((min / 60) + " h " + (min % 60) + " min");
			        setHorizontalAlignment(SwingConstants.CENTER);

			        if (!isSelected) {
			            if (min < 100) {
			                setForeground(Color.GREEN);     
			            } else if (min <= 130) {
			                setForeground(Color.ORANGE);   
			            } else {
			                setForeground(Color.RED);     
			            }
			        }
			        return this;
			    }
			});
		  
		  
		  tabla.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
			    private static final long serialVersionUID = 1L;

			    
			    public Component getTableCellRendererComponent(JTable table, Object value,
			            boolean isSelected, boolean hasFocus, int row, int column) {
			        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

			        double nota = (Double) value;
			        if(nota == 0) {
			        	setText("-");
			        }else {
			        	setText(String.format("%.1f", nota));
			        }
			        
			        setHorizontalAlignment(SwingConstants.CENTER);

			        if (!isSelected) {
			            if (nota == 0) {
			                setBackground(Color.WHITE);                      
			            } else if (nota < 2.5) {
			                setBackground(Color.RED);         
			            } else if (nota < 3.5) {
			                setBackground(Color.ORANGE);         
			            } else {
			                setBackground(Color.GREEN);         
			            }
			        }
			        return this;
			    }
			});
		  
		  tabla.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
			    private static final long serialVersionUID = 1L;

			    @Override
			    public Component getTableCellRendererComponent(JTable table, Object value,
			            boolean isSelected, boolean hasFocus, int row, int column) {
			        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			        setHorizontalAlignment(SwingConstants.CENTER);
			        
			        if(!isSelected) {
			        	if(value.equals("V")) {
			        		setForeground(Color.BLUE);
			        		setBackground(Color.WHITE);
			        	}else {
			        		setForeground(Color.BLACK);
			        	}
			        }
			        return this;
			    }
		  });
		  
		  
		  JScrollPane marg = new JScrollPane(tabla);
		  marg.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0)); 
		  
		  JLabel lblVacia = new JLabel("Aún no se ha guardado ninguna película", SwingConstants.CENTER);
		  lblVacia.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 16));
		  
		  cardLayout = new CardLayout();
		  panelCentro =new JPanel(cardLayout);
		  panelCentro.add(marg,"TABLA");
		  panelCentro.add(lblVacia, "VACIA");
		  add(panelCentro, BorderLayout.CENTER);
		  
		  JButton btnFicha = new JButton("Ficha");
		  JButton btnMasTarde = new JButton("Ver más tarde");
		  JButton btnQuitar = new JButton("Quitar");
		  JButton btnVista = new JButton("Vista/No vista");
		  
		  JPanel panelBotones = new JPanel(new GridLayout(4,1,5,5));
		  panelBotones.add(btnFicha);
		  panelBotones.add(btnMasTarde);
		  panelBotones.add(btnQuitar);
		  panelBotones.add(btnVista);
		  
		  JPanel panelEste = new JPanel(new BorderLayout());
		  panelEste.setBorder(BorderFactory.createEmptyBorder(30,10,10,15));
		  JPanel columna= new JPanel();
		  columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
		  panelBotones.setAlignmentX(Component.LEFT_ALIGNMENT);
		  columna.add(panelBotones);
		  columna.add(Box.createVerticalStrut(40));
		  columna.add(lblPoster);
		  
		  panelEste.add(columna, BorderLayout.NORTH);
		  add(panelEste, BorderLayout.EAST);
		  
		  cargarTabla();

		  tabla.getSelectionModel().addListSelectionListener(e -> {
			    if (!e.getValueIsAdjusting()) {
			        mostrarPoster();
			    }
			});

		  btnQuitar.addActionListener(e -> quitarPelicula());
		  btnMasTarde.addActionListener(e -> moverAPendientes());
		  btnFicha.addActionListener(e -> verFicha());
		  btnVista.addActionListener(e -> cambiarVista());
		  
		  
		  
		  
		  
		  
		  
		  
		  lblGenero = new JLabel(generoMasGuardado());
		  lblGenero.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		  lblAntigua = new JLabel(masAntigua());
		  lblAntigua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		  lblCorta = new JLabel(durMasLarga(false));
		  lblCorta.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		  lblLarga = new JLabel(durMasLarga(true));
		  lblLarga.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));

		  
		  
		  JPanel pAntigua = new JPanel(new GridLayout(2,2,10,5));
		  pAntigua.add(lblGenero);
		  pAntigua.add(lblCorta);
		  pAntigua.add(lblAntigua);	  
		  pAntigua.add(lblLarga);
		  
		  JPanel panelSur = new JPanel(new BorderLayout());
		  panelSur.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
		  panelSur.add(pAntigua, BorderLayout.WEST);
		  add(panelSur, BorderLayout.SOUTH);
		  actualizarVista();
	  }
	  
	  private String generoMasGuardado() {
		  if(peliculas.isEmpty()) {
			  return "Género mas guardado: ---";
		  }
		  HashMap<Genero, Integer> contador = new HashMap<>();
		  for(Pelicula p : peliculas) {
			  Genero g = p.getGenero();
			  if(contador.containsKey(g)) {
				  contador.put(g, contador.get(g)+1);
			  }else {
				  contador.put(g, 1);
			  }
		  }
		  
		  Genero mejor = null;
		  int max = 0;
		  for (Genero g :  contador.keySet()) {
			  if(contador.get(g)> max) {
				  max = contador.get(g);
				  mejor = g;
			  }
		  }
		  return "Género mas guardado: " + mejor + " ("+max+")";
	  }
	  
	  
	// texto de la última columna: "V" si está vista, vacío si no
	  private String textoVista(Pelicula p) {
	      if (GestorBD.estaEnLista(usuario, p, TipoLista.VISTAS)) {
	          return "V";
	      }
	      return "";
	  }

	  private void cargarTabla() {
		    modelo.setRowCount(0);

		    for (Pelicula p : peliculas) {
		        modelo.addRow(new Object[] {
		            p.getTitulo(),
		            p.getGenero().toString(),
		            p.getDuracionMin(),
		            GestorBD.getNotaMedia(p),
		            textoVista(p)
		        });
		    }
		}
	  
	  private Pelicula getPeliculaSeleccionada() {
		    int fila = tabla.getSelectedRow();
		    if (fila == -1) {
		        JOptionPane.showMessageDialog(this, "Selecciona una película primero");
		        return null;
		    }
		    fila = tabla.convertRowIndexToModel(fila);
		    return peliculas.get(fila);
		}
	  
	  private void actualizarVista() {
		  if(peliculas.isEmpty()) {
			  cardLayout.show(panelCentro, "VACIA");
		  }else {
			  cardLayout.show(panelCentro,  "TABLA");
		  }
	  }
	  
	  private void quitarPelicula() {
		    Pelicula p = getPeliculaSeleccionada();
		    if (p == null) {
		        return;
		    }

		    int opcion = JOptionPane.showConfirmDialog(this,
		            "¿Quitar \"" + p.getTitulo() + "\" de Mi lista?",
		            "Confirmar", JOptionPane.YES_NO_OPTION);
		    if (opcion != JOptionPane.YES_OPTION) {
		        return;
		    }

		    GestorBD.quitarDeLista(usuario, p, TipoLista.GUARDADAS);
		    peliculas.remove(p);
		    cargarTabla();
		    actualizarTextos();
		}

		private void moverAPendientes() {
		    Pelicula p = getPeliculaSeleccionada();
		    if (p == null) {
		        return;
		    }

		    GestorBD.quitarDeLista(usuario, p, TipoLista.GUARDADAS);
		    GestorBD.anadirALista(usuario, p, TipoLista.PENDIENTES);
		    peliculas.remove(p);
		    cargarTabla();
		    actualizarTextos();
		    JOptionPane.showMessageDialog(this, "\"" + p.getTitulo() + "\" movida a Pendientes");
		}

		private void verFicha() {
		    Pelicula p = getPeliculaSeleccionada();
		    if (p == null) {
		        return;
		    }

		    JOptionPane.showMessageDialog(this,
		            p.getTitulo() + " (" + p.getAnyo() + ")\n" + p.getSinopsis(),
		            "Ficha", JOptionPane.INFORMATION_MESSAGE);
		}

		private void cambiarVista() {
		    Pelicula p = getPeliculaSeleccionada();
		    if (p == null) {
		        return;
		    }

		    if (GestorBD.estaEnLista(usuario, p, TipoLista.VISTAS)) {
		        GestorBD.quitarDeLista(usuario, p, TipoLista.VISTAS);
		    } else {
		        GestorBD.anadirALista(usuario, p, TipoLista.VISTAS);
		    }
		    cargarTabla();
		}

		private void actualizarTextos() {
		    lblContador.setText("(" + peliculas.size() + ")");
		    lblGenero.setText(generoMasGuardado());
		    lblAntigua.setText(masAntigua());
		    lblCorta.setText(durMasLarga(false));
		    lblLarga.setText(durMasLarga(true));
		    actualizarVista();
		}

		private void mostrarPoster() {
		    int fila = tabla.getSelectedRow();
		    if (fila == -1) {
		        ponerSinImagen();
		        return;
		    }

		    fila = tabla.convertRowIndexToModel(fila);
		    ImageIcon icono = cargarPoster(peliculas.get(fila));
		    if (icono == null) {
		        ponerSinImagen();
		    } else {
		        lblPoster.setText("");
		        lblPoster.setIcon(icono);
		    }
		}

		private void ponerSinImagen() {
		    lblPoster.setIcon(null);
		    lblPoster.setText("Sin imagen");
		}
	  
	  private String masAntigua() {
		  Pelicula p = GestorBD.getPeliculaMasAntigua(usuario, TipoLista.GUARDADAS);
		  if(p==null) {
			  return "Más tiempo: ---";
		  }
		  return "Más tiempo: " + p.getTitulo();
	  }
	  
	  private ImageIcon cargarPoster(Pelicula p) {
		    File f = new File("resources/img/" + p.getId() + ".jpg");
		    if (!f.exists()) {
		        return null;
		    }
		    Image img = new ImageIcon(f.getPath()).getImage()
		            .getScaledInstance(150, 170, Image.SCALE_SMOOTH);
		    return new ImageIcon(img);
		}
	  
	  private JPanel leyenda() {
		    JPanel pLeyenda = new JPanel();
		    pLeyenda.setLayout(new BoxLayout(pLeyenda, BoxLayout.Y_AXIS));
		    pLeyenda.setBorder(BorderFactory.createCompoundBorder(
		            BorderFactory.createTitledBorder("Leyenda"),
		            BorderFactory.createEmptyBorder(0, 0, 0, 0)));

		    
		    JPanel filaDur = new JPanel(new GridLayout(1, 4, 6, 0));
		    filaDur.add(etiquetaFila("Duración:"));
		    filaDur.add(crearTexto("< 100 min", Color.GREEN));
		    filaDur.add(crearTexto("100-130 min", Color.ORANGE));
		    filaDur.add(crearTexto("> 130 min", Color.RED));

		    
		    JPanel filaVal = new JPanel(new GridLayout(1, 4, 6, 0));
		    filaVal.add(etiquetaFila("Valoración:"));
		    filaVal.add(crearCuadro("1 - 2,4", Color.RED));
		    filaVal.add(crearCuadro("2,5 - 3,4", Color.ORANGE));
		    filaVal.add(crearCuadro("3,5 - 5", Color.GREEN));

		    pLeyenda.add(filaDur);
		    pLeyenda.add(Box.createVerticalStrut(4));
		    pLeyenda.add(new JSeparator());
		    pLeyenda.add(Box.createVerticalStrut(4));
		    pLeyenda.add(filaVal);
		    return pLeyenda;
		}

	  private JLabel etiquetaFila(String texto) {
		    JLabel l = new JLabel(texto);
		    l.setFont(l.getFont().deriveFont(Font.BOLD));
		    return l;
		}
	  
	  private JLabel crearTexto(String texto, Color color) {
		    JLabel l = new JLabel(texto, SwingConstants.CENTER);
		    l.setForeground(color);
		    l.setFont(l.getFont().deriveFont(Font.BOLD));
		    return l;
		}
	  
	  private JLabel crearCuadro(String texto, Color fondo) {
		    JLabel l = new JLabel(texto, SwingConstants.CENTER);
		    l.setOpaque(true);
		    l.setBackground(fondo);
		    l.setPreferredSize(new Dimension(60, 22));
		    return l;
		}
	  
	  private JPanel crearFiltros() {
		    txtBuscar = new JTextField(12);
		    cbGenero = new JComboBox<String>();
		    cbGenero.addItem("Todos");
		    for (Genero g : Genero.values()) {
		        cbGenero.addItem(g.toString());
		    }

		    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		    JLabel lblNombre = new JLabel("Nombre: ");
		    panel.add(lblNombre);
		    panel.add(txtBuscar);
		    JLabel lblGen = new JLabel("Genero: ");
		    panel.add(lblGen);
		    panel.add(cbGenero);
		    return panel;
		}
	  
	  private String durMasLarga(boolean larga) {
		  String etiqueta;
		  if (larga) {
		      etiqueta = "Más larga: ";
		  } else {
		      etiqueta = "Más corta: ";
		  }
		    if (peliculas.isEmpty()) {
		        return etiqueta + "---";
		    }
		    Pelicula elegida = peliculas.get(0);
		    for (Pelicula p : peliculas) {
		        if (larga && p.getDuracionMin() > elegida.getDuracionMin()) {
		            elegida = p;
		        }
		        if (!larga && p.getDuracionMin() < elegida.getDuracionMin()) {
		            elegida = p;
		        }
		    }
		    return etiqueta + elegida.getTitulo() + " (" + elegida.getDuracionTexto() + ")";
		}
	  
	  
	  
	  public static void main(String[] args) {
		  GestorBD.inicializar();
		  Usuario u = GestorBD.login("usuario", "1234");
		  new VentanaMiLista(u, GestorBD.getLista(u, TipoLista.GUARDADAS)).setVisible(true);
		}
}
