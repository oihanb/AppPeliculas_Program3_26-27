package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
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

import db.EntradaListaDAO;
import domain.Genero;
import domain.Pelicula;
import domain.TipoLista;
import domain.Usuario;

public class VentanaMiLista extends JFrame{
	  private static final long serialVersionUID = 1L;
	  private List<Pelicula> peliculas;
	  private JLabel lblGenero;
	  
	  
	  public VentanaMiLista(VentanaMenuPrincipal menu, TipoLista tipo) throws SQLException {
		  Usuario usuario = menu.getUsuario();
		  EntradaListaDAO listas = new EntradaListaDAO();
		  var entradas = listas.listar(usuario, tipo);
		  this.peliculas = new ArrayList<>(entradas.keySet());
		  boolean vistas = tipo == TipoLista.VISTAS;
		  
		  setTitle(vistas ? "Vistas" : "Mi lista");
		  setSize(700, 450);
		  setLocationRelativeTo(null);
		  setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		  setLayout(new BorderLayout());
		  
		  JButton btnVolver = new JButton("Volver");
		  JPanel panelNorte = new JPanel(new FlowLayout(FlowLayout.LEFT));
		  panelNorte.add(btnVolver);
		  add(panelNorte, BorderLayout.NORTH);
		  btnVolver.addActionListener(e -> dispose());
		  addWindowListener(new WindowAdapter() {
			  @Override
			  public void windowClosed(WindowEvent e) {
				  menu.mostrar();
			  }
		  });
		  
		  String[] columnas = vistas ? new String[] {"Título", "Género", "Duración", "Mi nota"}
				  : new String[] {"Título", "Género", "Duración"};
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
		  if (!vistas) {
			  panelBotones.add(btnMasTarde);
		  }
		  panelBotones.add(btnQuitar);
		  
		  JPanel panelEste = new JPanel(new BorderLayout());
		  panelEste.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
		  panelEste.add(panelBotones, BorderLayout.NORTH);
		  add(panelEste, BorderLayout.EAST);
		  
		  
		  for(Pelicula p : peliculas) {
			  if (vistas) {
				  modelo.addRow(new Object[] {p.getTitulo(), p.getGenero(), p.getDuracionTexto(), entradas.get(p)});
			  } else {
				  modelo.addRow(new Object[] {p.getTitulo(), p.getGenero(), p.getDuracionTexto()});
			  }
		  }
		  
		  btnQuitar.addActionListener(e ->{
			  int fila = tabla.getSelectedRow();
			  if(fila== -1){
				  JOptionPane.showMessageDialog(this, "Selecciona una película primero");
				  return;				  
			  }
			  try {
				  listas.quitar(usuario, peliculas.get(fila), tipo);
			  } catch (SQLException ex) {
				  mostrarError(ex);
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

			    try {
			        listas.moverAPendientes(usuario, p);
			    } catch (SQLException ex) {
			        mostrarError(ex);
			        return;
			    }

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
			    Pelicula p = peliculas.get(fila);
			    JOptionPane.showMessageDialog(this, p.getTitulo() + "\n" + p.getSinopsis());
			});
		  
		  lblGenero = new JLabel(generoMasGuardado());
		  lblGenero.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));
		  if (!vistas) {
			  add(lblGenero, BorderLayout.SOUTH);
		  }
	  }

	  private void mostrarError(SQLException ex) {
		  JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de base de datos", JOptionPane.ERROR_MESSAGE);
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
	  
	  
}
