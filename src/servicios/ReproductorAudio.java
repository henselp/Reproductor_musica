package servicios;

import javazoom.jl.player.Player;
import java.io.*;
import javax.swing.*;

public class ReproductorAudio {

    private static Player reproductor;
    private static Thread hiloReproduccion;

    public static void detener() {
        try {
            if (reproductor != null) {
                reproductor.close();
                reproductor = null;
            }
            if (hiloReproduccion != null && hiloReproduccion.isAlive()) {
                hiloReproduccion.interrupt();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al detener: " + e.getMessage());
        }
    }

    public static void reproducir(String nombreArchivo) {
        detener();
        try {
            File archivo = new File(nombreArchivo);
            if (!archivo.exists()) {
                JOptionPane.showMessageDialog(null, "No se encontró el archivo: " + nombreArchivo);
                return;
            }

            FileInputStream fis = new FileInputStream(archivo);
            BufferedInputStream bis = new BufferedInputStream(fis);
            reproductor = new Player(bis);

            hiloReproduccion = new Thread(() -> {
                try {
                    reproductor.play();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null, "Error al reproducir: " + e.getMessage());
                }
            });
            hiloReproduccion.start();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al iniciar reproducción: " + e.getMessage());
        }
    }
}
