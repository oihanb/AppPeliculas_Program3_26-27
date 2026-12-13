package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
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
	  
	  
	  public VentanaMiLista(Usuario usuario, List<Pelicula> peliculas){
		  this.peliculas = peliculas;
		  this.usuario = usuario;
		  
		  setTitle("Mi lista");
		  setSize(700, 450);
		  setLocationRelativeTo(null);
		  setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		  setLayout(new BorderLayout());
		  
		  JButton btnVolver = new JButton("Volver");
		  JLabel lblTitulo = new JLabel("Mi Lista");
		  lblTitulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
		  JPanel panelNorte = new JPanel(new FlowLayout(FlowLayout.LEFT, 10 ,5));
		  panelNorte.add(btnVolver);
		  panelNorte.add(lblTitulo);
		  add(panelNorte, BorderLayout.NORTH);
		  btnVolver.addActionListener(e -> dispose());
		  
		  String[] columnas = {"Título", "Género", "Duración", "Valoración"};
		  DefaultTableModel modelo= new DefaultTableModel(columnas, 0) {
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
		  
		  JTable tabla = new JTable(modelo);
		  tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		  tabla.setAutoCreateRowSorter(true);
		  
		  
		  tabla.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
			    private static final long serialVersionUID = 1L;

			    @Override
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

			    @Override
			    public Component getTableCellRendererComponent(JTable table, Object value,
			            boolean isSelected, boolean hasFocus, int row, int column) {
			        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

			        double nota = (Double) value;
			        setText(nota == 0 ? "-" : String.format("%.1f", nota));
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
		  
		  
		  JScrollPane marg = new JScrollPane(tabla);
		  marg.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0)); 
		  add(marg, BorderLayout.CENTER);
		  
		  JButton btnFicha = new JButton("Ficha");
		  JButton btnMasTarde = new JButton("Ver más tarde");
		  JButton btnQuitar = new JButton("Quitar");
		  
		  JPanel panelBotones = new JPanel(new GridLayout(3,1,5,5));
		  panelBotones.add(btnFicha);
		  panelBotones.add(btnMasTarde);
		  panelBotones.add(btnQuitar);
		  
		  JPanel panelEste = new JPanel(new BorderLayout());
		  panelEste.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
		  panelEste.add(panelBotones, BorderLayout.NORTH);
		  add(panelEste, BorderLayout.EAST);
		  
		  
		  for(Pelicula p : peliculas) {
			  modelo.addRow(new Object[] {
					  p.getTitulo(), p.getGenero().toString(), p.getDuracionMin(), GestorBD.getNotaMedia(p)
			  });
		  }
		  
		  btnQuitar.addActionListener(e ->{
			  int fila = tabla.getSelectedRow();
			  if(fila== -1){
				  JOptionPane.showMessageDialog(this, "Selecciona una película primero");
				  return;				  
			  }
			  fila = tabla.convertRowIndexToModel(fila);
			// se quita de la BD y luego de la tabla
			  GestorBD.quitarDeLista(usuario, peliculas.get(fila), TipoLista.GUARDADAS);
			  peliculas.remove(fila);
			  modelo.removeRow(fila);
			  lblGenero.setText(generoMasGuardado());
		  });
		  
		  btnMasTarde.addActionListener(e -> {
			    int fila = tabla.getSelectedRow();
			    if (fila == -1) {
			        JOptionPane.showMessageDialog(this, "Selecciona una película primero");
			        return;
			    }
			    fila = tabla.convertRowIndexToModel(fila);
			    Pelicula p = peliculas.get(fila);
			 // pasa de Mi lista a Pendientes en la BD
			    GestorBD.quitarDeLista(usuario, p, TipoLista.GUARDADAS);
			    GestorBD.anadirALista(usuario, p, TipoLista.PENDIENTES);
			    peliculas.remove(fila);
			    modelo.removeRow(fila);
			    JOptionPane.showMessageDialog(this, "\"" + p.getTitulo() + "\" movida a Pendientes");
			    lblGenero.setText(generoMasGuardado());
			});
		  
		  btnFicha.addActionListener(e -> {
			  int fila = tabla.getSelectedRow();
			  if (fila == -1) {
			  JOptionPane.showMessageDialog(this, "Selecciona una película primero");
			  return;
			  }
			  fila = tabla.convertRowIndexToModel(fila);
			  Pelicula p = peliculas.get(fila);
			  JOptionPane.showMessageDialog(this, p.getTitulo() + " (" + p.getAnyo() + ")\n" + p.getSinopsis(),
			  "Ficha", JOptionPane.INFORMATION_MESSAGE);
			});
		  
		  lblGenero = new JLabel(generoMasGuardado());
		  lblGenero.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		  
		  JPanel panelSur = new JPanel(new BorderLayout());
		  panelSur.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		  panelSur.add(lblGenero, BorderLayout.WEST);
		  panelSur.add(leyenda(), BorderLayout.EAST);
		  add(panelSur, BorderLayout.SOUTH);
	  }
	  
	  private String generoMasGuardado() {
		  if(peliculas.isEmpty()) {
			  return "Género mas guardado: ---";
		  }
		  HashMap<Genero, Integer> contador = new HashMap<>();
		  for(Pelicula p : peliculas) {
			  contador.put(p.getGenero(), contador.getOrDefault(p.getGenero(), 0) + 1);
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
	  
	  private JPanel leyenda() {
		    JPanel pLeyenda = new JPanel();
		    pLeyenda.setLayout(new BoxLayout(pLeyenda, BoxLayout.Y_AXIS));
		    pLeyenda.setBorder(BorderFactory.createCompoundBorder(
		            BorderFactory.createTitledBorder("Leyenda"),
		            BorderFactory.createEmptyBorder(2, 8, 2, 8)));

		    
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
	  
	  
	  public static void main(String[] args) {
		  GestorBD.inicializar();
		  Usuario u = GestorBD.login("usuario", "1234");
		  new VentanaMiLista(u, GestorBD.getLista(u, TipoLista.GUARDADAS)).setVisible(true);
		}
}
