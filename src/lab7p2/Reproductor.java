/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab7p2;

import javazoom.jl.player.Player;
import java.io.FileInputStream;

/**
 *
 * @author adrianaguilar
 */


public class Reproductor {
    private Player player;
    private FileInputStream fis;
    private String ruta;
    private boolean pausado = false;
    private int pauseLocation;
    private int songTotalLength;

    public void play(String ruta) {
        try {
            stop(); // detener cualquier reproducción previa
            this.ruta = ruta;
            fis = new FileInputStream(ruta);
            songTotalLength = fis.available();
            player = new Player(fis);

            new Thread(() -> {
                try {
                    player.play();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void pause() {
        try {
            if (player != null) {
                pauseLocation = fis.available();
                player.close();
                pausado = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void resume() {
        try {
            if (pausado) {
                fis = new FileInputStream(ruta);
                fis.skip(songTotalLength - pauseLocation);
                player = new Player(fis);

                new Thread(() -> {
                    try {
                        player.play();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();

                pausado = false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stop() {
        if (player != null) {
            player.close();
        }
    }
}
