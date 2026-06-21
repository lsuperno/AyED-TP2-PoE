package org.ayed.poe.ui.resourceManagers;

import javafx.scene.image.Image;
import org.ayed.poe.objetos.TipoArma;

public final class SpriteManager {

    private SpriteManager() {}

    // Espada
    private static final Image ESPADA =
            cargar("/images/personaje/front_swordv2.png");
    private static final Image ESPADA_ATAQUE =
            cargar("/images/personaje/front_sword_attkv2.png");

    // Arco
    private static final Image ARCO =
            cargar("/images/personaje/front_bowv2.png");
    private static final Image ARCO_ATAQUE =
            cargar("/images/personaje/front_bow_attk.png");

    // Maza
    private static final Image MAZA =
            cargar("/images/personaje/front_mazav2.png");
    private static final Image MAZA_ATAQUE =
            cargar("/images/personaje/front_maza_attkv2.png");

    // Magia
    private static final Image MAGIA =
            cargar("/images/personaje/front_magikv2.png");
    private static final Image MAGIA_ATAQUE =
            cargar("/images/personaje/front_magik_attk.png");


    private static Image cargar(String ruta) {
        return new Image(SpriteManager.class.getResourceAsStream(ruta));
    }

    /**
     * Devuelve el sprite correspondiente al arma y estado.
     */
    public static Image obtenerSprite(TipoArma arma, boolean atacando) {

        return switch (arma) {

            case ESPADA_LARGA ->
                    atacando ? ESPADA_ATAQUE : ESPADA;

            case ARCO ->
                    atacando ? ARCO_ATAQUE : ARCO;

            case MAZA ->
                    atacando ? MAZA_ATAQUE : MAZA;

            case VARITA ->
                    atacando ? MAGIA_ATAQUE : MAGIA;
        };
    }
}