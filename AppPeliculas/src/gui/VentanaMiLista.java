package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import domain.Genero;
import domain.Pelicula;
import domain.Usuario;

public class VentanaMiLista extends JFrame{
	  private static final long serialVersionUID = 1L;
	  private List<Pelicula> peliculas;
	  private JLabel lblGenero;
	  
	  
	  public VentanaMiLista(Usuario usuario, List<Pelicula> peliculas){
		  this.peliculas = peliculas;
		  
		  setTitle("Mi lista");
		  setSize(700, 450);
		  setLocationRelativeTo(null);
		  setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		  setLayout(new BorderLayout());
		  
		  JButton btnVolver = new JButton("Volver");
		  JPanel panelNorte = new JPanel(new FlowLayout(FlowLayout.LEFT));
		  panelNorte.add(btnVolver);
		  add(panelNorte, BorderLayout.NORTH);
		  btnVolver.addActionListener(e -> dispose());
		  
		  String[] columnas = {"Título", "Género", "Duración"};
		  DefaultTableModel modelo= new DefaultTableModel(columnas, 0) {
			  private static final long serialVersionUID = 1L;
			  
			  public boolean isCellEditable(int row, int column) {
				  return false;
			  }
		  };
		  
		  JTable tabla = new JTable(modelo);
		  tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		  
		  add(new JScrollPane(tabla), BorderLayout.CENTER);
		  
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
					  p.getTitulo(), p.getGenero(), p.getDuracionTexto()
			  });
		  }
		  
		  btnQuitar.addActionListener(e ->{
			  int fila = tabla.getSelectedRow();
			  if(fila== -1){
				  JOptionPane.showMessageDialog(this, "Selecciona una película primero");
				  return;				  
			  }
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
			    Pelicula p = peliculas.get(fila);

			    // TODO (cuando exista el gestor):
			    // gestor.quitarDeLista(usuario, p, TipoLista.GUARDADAS);
			    // gestor.anadirALista(usuario, p, TipoLista.PENDIENTES);

			    peliculas.remove(fila);
			    modelo.removeRow(fila);
			    JOptionPane.showMessageDialog(this, "\"" + p.getTitulo() + "\" movida a Pendientes");
			    lblGenero.setText(generoMasGuardado());
			});
		  
		  btnFicha.addActionListener(e -> {
			    JOptionPane.showMessageDialog(this, "En desarrollo");
			});
		  
		  lblGenero = new JLabel(generoMasGuardado());
		  lblGenero.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));
		  add(lblGenero, BorderLayout.SOUTH);
	  }
	  
	  private String generoMasGuardado() {
		  if(peliculas.isEmpty()) {
			  return "Genero mas guardado: ---";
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
		  return "Genero mas guardado: " + mejor + " ("+max+")";
	  }
	  
	  
	  public static void main(String[] args) {
		    List<Pelicula> pruebas = new ArrayList<>();
		    pruebas.add(new Pelicula(1, "Titanic", "James Cameron", 1997, 195,
		            Genero.DRAMA, "Sinopsis", 9.99, 3.99));
		    pruebas.add(new Pelicula(2, "Superbad", "Greg Mottola", 2007, 113,
		            Genero.COMEDIA, "Sinopsis", 7.99, 2.99));

		    new VentanaMiLista(null, pruebas).setVisible(true);
		}
}
