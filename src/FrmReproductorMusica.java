import javax.swing.*;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import servicios.MusitecaServicio;
import servicios.ReproductorAudio;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class FrmReproductorMusica extends JFrame {

    private JTree arbol;
    private JLabel lblFoto;
    private JTextArea txtLetra;
    private DefaultMutableTreeNode nodoRaiz;
    private double escala = 1.0;
    private JButton btnReproducir;
    private boolean reproduciendo = false; 

    public FrmReproductorMusica() {
        setSize(800, 500);
        setTitle("Reproductor de Música");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // panel arriba
        JToolBar barra = new JToolBar();
        btnReproducir = new JButton(new ImageIcon(getClass().getResource("/iconos/Himno.png")));
        btnReproducir.setToolTipText("Reproducir / Detener canción");
        btnReproducir.addActionListener(e -> alternarReproduccion());
        barra.add(btnReproducir);
        add(barra, BorderLayout.NORTH);

        // izquierdo
        nodoRaiz = new DefaultMutableTreeNode("Artistas");
        arbol = new JTree(new DefaultTreeModel(nodoRaiz));
        JScrollPane spArbol = new JScrollPane(arbol);
        spArbol.setPreferredSize(new Dimension(250, 0));

        //panel foto
        lblFoto = new JLabel("", SwingConstants.CENTER);
        lblFoto.addMouseWheelListener(e -> {
            if (e.getWheelRotation() < 0)
                escala *= 1.1;
            else
                escala /= 1.1;
            mostrarFoto();
        });
        JPanel panelFoto = new JPanel(new BorderLayout());
        panelFoto.add(lblFoto, BorderLayout.CENTER);

        //panel letra
        txtLetra = new JTextArea();
        txtLetra.setEditable(false);
        txtLetra.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane spLetra = new JScrollPane(txtLetra);
        spLetra.setBorder(BorderFactory.createTitledBorder("Letra de la Canción"));
        JPanel panelLetra = new JPanel(new BorderLayout());
        panelLetra.add(spLetra, BorderLayout.CENTER);

        //pestañas
        JTabbedPane pestañas = new JTabbedPane();
        pestañas.addTab("Foto", panelFoto);
        pestañas.addTab("Letra", panelLetra);

        JPanel panelDerecho = new JPanel(new BorderLayout());
        panelDerecho.add(pestañas, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, spArbol, panelDerecho);
        splitPane.setDividerLocation(250);
        add(splitPane, BorderLayout.CENTER);

        MusitecaServicio.cargarDatos();
        MusitecaServicio.mostrar(nodoRaiz);

        arbol.addTreeSelectionListener(new TreeSelectionListener() {
            @Override
            public void valueChanged(TreeSelectionEvent e) {
                mostrarFoto();
                txtLetra.setText("");
            }
        });

        pestañas.addChangeListener(e -> {
            if (pestañas.getSelectedIndex() == 1) {
                mostrarLetra();
            }
        });
    }

    // reproducir y detener
    private void alternarReproduccion() {
        if (!reproduciendo) {
            reproducirCancion();
            reproduciendo = true;
        } else {
            ReproductorAudio.detener();
            reproduciendo = false;
        }
    }

    private String getArtistaSeleccionado() {
        DefaultMutableTreeNode nodoSeleccionado = (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();
        if (nodoSeleccionado == null) return null;
        if (nodoSeleccionado.getParent() == null) return null;

        if (nodoSeleccionado.getParent() == nodoRaiz)
            return nodoSeleccionado.toString();

        return nodoSeleccionado.getParent().toString();
    }

    private String getCancionSeleccionada() {
        DefaultMutableTreeNode nodoSeleccionado = (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();
        if (nodoSeleccionado == null) return null;

        if (nodoSeleccionado.getParent() != nodoRaiz)
            return nodoSeleccionado.toString();

        return null;
    }

    private void mostrarFoto() {
        String artista = getArtistaSeleccionado();
        if (artista == null) {
            lblFoto.setIcon(null);
            lblFoto.setText("Selecciona un artista");
            return;
        }

        String rutaFoto = "src/fotos/" + artista + ".jpg";
        File archivo = new File(rutaFoto);
        if (archivo.exists()) {
            ImageIcon imagen = new ImageIcon(rutaFoto);
            int ancho = (int) (imagen.getIconWidth() * escala);
            int alto = (int) (imagen.getIconHeight() * escala);
            lblFoto.setIcon(new ImageIcon(imagen.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH)));
            lblFoto.setText("");
        } else {
            lblFoto.setIcon(null);
            lblFoto.setText("No hay foto disponible");
        }
    }

    private void mostrarLetra() {
        String cancion = getCancionSeleccionada();

        if (cancion == null) {
            txtLetra.setText("Selecciona una canción para ver la letra.");
            return;
        }

        String rutaLetra = "src/letras/" + cancion + ".txt";
        File archivo = new File(rutaLetra);

        if (archivo.exists()) {
            try {
                String contenido = new String(Files.readAllBytes(archivo.toPath()), "UTF-8");
                txtLetra.setText(contenido);
            } catch (IOException e) {
                txtLetra.setText("Error al leer la letra: " + e.getMessage());
            }
        } else {
            txtLetra.setText("No se encontró la letra para esta canción.");
        }
    }

    private void reproducirCancion() {
        String artista = getArtistaSeleccionado();
        String cancion = getCancionSeleccionada();

        if (artista != null && cancion != null) {
            MusitecaServicio.reproducir(artista, cancion);
        } else {
            JOptionPane.showMessageDialog(this, "Selecciona una canción para reproducir.");
        }
    }
}
