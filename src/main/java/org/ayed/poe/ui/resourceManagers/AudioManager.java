package org.ayed.poe.ui.resourceManagers;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class AudioManager {

    private static MediaPlayer mediaPlayer;
    private static String musicaActual;

    /**
     * Reproduce una música en bucle.
     * Si ya está sonando esa misma pista, no la reinicia.
     *
     * @param ruta Ruta del recurso, por ejemplo "/audio/menu.mp3"
     */
    public static void reproducir(String ruta) {

        if (ruta.equals(musicaActual) && mediaPlayer != null) {
            return;
        }

        detener();

        Media media = new Media(
                AudioManager.class.getResource(ruta).toExternalForm()
        );

        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        mediaPlayer.setVolume(0.1);

        mediaPlayer.play();

        musicaActual = ruta;
    }

    /**
     * Detiene la música actual.
     */
    public static void detener() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }

        musicaActual = null;
    }

    /**
     * Pausa la reproducción.
     */
    public static void pausar() {
        if (mediaPlayer != null) {
            mediaPlayer.pause();
        }
    }

    /**
     * Reanuda la reproducción.
     */
    public static void continuar() {
        if (mediaPlayer != null) {
            mediaPlayer.play();
        }
    }

    /**
     * Cambia el volumen (0.0 a 1.0).
     */
    public static void setVolumen(double volumen) {
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(volumen);
        }
    }

    /**
     * Devuelve el volumen actual.
     */
    public static double getVolumen() {
        if (mediaPlayer != null) {
            return mediaPlayer.getVolume();
        }
        return 0;
    }
}