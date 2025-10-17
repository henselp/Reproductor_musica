package servicios;

import java.io.File;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.tree.DefaultMutableTreeNode;

import com.fasterxml.jackson.databind.ObjectMapper;

import entidades.Artista;
import entidades.Artistas;
import entidades.Cancion;

public class MusitecaServicio {

    private static List<Artista> artistas;

    public static void cargarDatos() {
        String rutaArchivo = System.getProperty("user.dir") + "/src/datos/Musiteca.json";
        ObjectMapper mapeador = new ObjectMapper();

        try {
            Artistas datos = mapeador.readValue(new File(rutaArchivo), Artistas.class);
            artistas = datos.getArtistas();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error al cargar los datos del JSON: " + ex.getMessage());
        }
    }

    public static void mostrar(DefaultMutableTreeNode nodoRaiz) {
        if (artistas == null || artistas.isEmpty()) return;

        for (Artista artista : artistas) {
            DefaultMutableTreeNode nodoArtista = new DefaultMutableTreeNode(artista.getNombre());

            if (artista.getCanciones() != null) {
                for (Cancion cancion : artista.getCanciones()) {
                    DefaultMutableTreeNode nodoCancion = new DefaultMutableTreeNode(cancion.getTitulo());
                    nodoArtista.add(nodoCancion);
                }
            }
            nodoRaiz.add(nodoArtista);
        }
    }

    public static void reproducir(String artista, String cancion) {
        try {
            String nombreArchivo = "src/canciones/" + artista + " - " + cancion + ".mp3";
            File archivo = new File(nombreArchivo);

            if (!archivo.exists()) {
                JOptionPane.showMessageDialog(null, "No se encontró el archivo: " + nombreArchivo);
                return;
            }

            ReproductorAudio.reproducir(nombreArchivo);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error al reproducir la canción: " + ex.getMessage());
        }
    }
}
