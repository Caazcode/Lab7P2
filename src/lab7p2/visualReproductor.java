/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab7p2;

import javazoom.jl.player.Player;
import java.io.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class visualReproductor extends JFrame {
    private DefaultListModel<Cancion> playlistModel;
    private JList<Cancion> playlistView;
    private JLabel lblActual, portadaLabel, lblTiempo;
    private JButton btnPlay, btnPause, btnResume, btnAdd, btnRemove;
    private JProgressBar progressBar;

    private ArrayList<Cancion> playlist; 
    private Player player;
    private FileInputStream fis;
    private int songTotalLength;
    private int pauseLocation;
    private Cancion cancionActual;

    private Timer timer;
    private int tiempoActual;
    private int duracionCancion;

    private final String FILE_PATH = "playlist.dat";

    public visualReproductor() {
        setTitle("Reproductor de Música");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Color fondo = new Color(25, 25, 25);
        Color texto = Color.WHITE;

        playlist = cargarPlaylist();
        playlistModel = new DefaultListModel<>();
        playlistView = new JList<>(playlistModel);
        playlistView.setBackground(new Color(40, 40, 40));
        playlistView.setForeground(texto);
        playlistView.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(playlistView);

        for (Cancion c : playlist) playlistModel.addElement(c);

        lblActual = new JLabel("Ninguna canción reproduciéndose", SwingConstants.CENTER);
        lblActual.setForeground(texto);
        lblActual.setFont(new Font("Segoe UI", Font.BOLD, 16));

        lblTiempo = new JLabel("00:00 / 00:00", SwingConstants.CENTER);
        lblTiempo.setForeground(Color.LIGHT_GRAY);
        lblTiempo.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        portadaLabel = new JLabel();
        portadaLabel.setHorizontalAlignment(SwingConstants.CENTER);
        portadaLabel.setPreferredSize(new Dimension(300, 300));
        portadaLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        portadaLabel.setIcon(new ImageIcon(new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB)));

        progressBar = new JProgressBar(0, 100);
        progressBar.setForeground(new Color(29, 185, 84));
        progressBar.setBackground(new Color(60, 60, 60));
        progressBar.setPreferredSize(new Dimension(300, 20));
        progressBar.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        JPanel infoPanel = new JPanel(new GridLayout(3, 1));
        infoPanel.setBackground(fondo);
        infoPanel.add(lblActual);
        infoPanel.add(lblTiempo);
        infoPanel.add(progressBar);

        JPanel portadaPanel = new JPanel(new BorderLayout());
        portadaPanel.setBackground(fondo);
        portadaPanel.add(portadaLabel, BorderLayout.CENTER);
        portadaPanel.add(infoPanel, BorderLayout.SOUTH);

        btnPlay = crearBoton("▶ Reproducir", new Color(0, 123, 255), Color.BLACK);
        btnPause = crearBoton("⏸ Pausar", new Color(255, 193, 7), Color.BLACK);
        btnResume = crearBoton("⏯ Reanudar", new Color(23, 162, 184), Color.BLACK);

        JPanel panelControles = new JPanel(new FlowLayout());
        panelControles.setBackground(fondo);
        panelControles.add(btnPlay);
        panelControles.add(btnPause);
        panelControles.add(btnResume);

        JPanel eastPanel = new JPanel(new BorderLayout());
        eastPanel.setBackground(fondo);
        eastPanel.add(portadaPanel, BorderLayout.NORTH);
        eastPanel.add(panelControles, BorderLayout.SOUTH);

      
        btnAdd = crearBoton("Agregar Canción", new Color(29, 185, 84), Color.BLACK);
        btnRemove = crearBoton("Eliminar Canción", new Color(255, 76, 76), Color.BLACK);

        JPanel panelPlaylistBtns = new JPanel(new FlowLayout());
        panelPlaylistBtns.setBackground(fondo);
        panelPlaylistBtns.add(btnAdd);
        panelPlaylistBtns.add(btnRemove);

        setLayout(new BorderLayout());
        getContentPane().setBackground(fondo);
        add(scroll, BorderLayout.CENTER);
        add(eastPanel, BorderLayout.EAST);
        add(panelPlaylistBtns, BorderLayout.SOUTH);

        // Eventos
        btnAdd.addActionListener(e -> agregarCancion());
        btnRemove.addActionListener(e -> eliminarCancion());
        btnPlay.addActionListener(e -> reproducir());
        btnPause.addActionListener(e -> pausar());
        btnResume.addActionListener(e -> reanudar());

        playlistView.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int index = playlistView.getSelectedIndex();
                if (index >= 0) mostrarInfo(playlist.get(index));
            }
        });
    }

    private JButton crearBoton(String texto, Color fondo, Color letra) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(letra);
        btn.setBackground(fondo);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(150, 40));
        return btn;
    }

    private void agregarCancion() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Archivos MP3", "mp3"));
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            String titulo = file.getName().substring(0, file.getName().lastIndexOf('.'));

            JTextField artistaField = new JTextField("Desconocido");
            JTextField generoField = new JTextField("General");

            JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
            panel.add(new JLabel("Artista:"));
            panel.add(artistaField);
            panel.add(new JLabel("Género:"));
            panel.add(generoField);

            int result = JOptionPane.showConfirmDialog(this, panel, "Información de la canción", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                Cancion nueva = new Cancion(titulo, artistaField.getText(), generoField.getText(), file.getAbsolutePath(), null);
                playlist.add(nueva);
                playlistModel.addElement(nueva);
                guardarPlaylist();
            }
        }
    }

    private void eliminarCancion() {
        int index = playlistView.getSelectedIndex();
        if (index >= 0) {
            playlist.remove(index);
            playlistModel.remove(index);
            guardarPlaylist();
            portadaLabel.setIcon(new ImageIcon(new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB)));
            lblActual.setText("Ninguna canción reproduciéndose");
            lblTiempo.setText("00:00 / 00:00");
            progressBar.setValue(0);
            if (timer != null) timer.stop();
        }
    }

    private void reproducir() {
        int index = playlistView.getSelectedIndex();
        if (index >= 0) {
            detener();
            cancionActual = playlist.get(index);
            try {
                fis = new FileInputStream(cancionActual.rutaArchivo);
                songTotalLength = fis.available();
                player = new Player(fis);

                duracionCancion = songTotalLength / 16000;
                tiempoActual = 0;
                lblTiempo.setText("00:00 / " + formatoTiempo(duracionCancion));
                progressBar.setMaximum(duracionCancion);
                progressBar.setValue(0);

                if (timer != null) timer.stop();
                timer = new Timer(1000, e -> {
                    if (tiempoActual < duracionCancion) {
                        tiempoActual++;
                        lblTiempo.setText(formatoTiempo(tiempoActual) + " / " + formatoTiempo(duracionCancion));
                        progressBar.setValue(tiempoActual);
                    }
                });
                timer.start();

                new Thread(() -> {
                    try {
                        lblActual.setText("Reproduciendo: " + cancionActual.titulo + " - " + cancionActual.artista + " (" + cancionActual.genero + ")");
                        player.play();
                        if (timer != null) timer.stop();
                    } catch (Exception e) { e.printStackTrace(); }
                }).start();
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    private void pausar() {
        try {
            if (player != null) {
                pauseLocation = fis.available();
                player.close();
                if (timer != null) timer.stop();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void reanudar() {
        try {
            if (cancionActual != null) {
                fis = new FileInputStream(cancionActual.rutaArchivo);
                fis.skip(songTotalLength - pauseLocation);
                player = new Player(fis);

                if (timer != null) timer.start();

                new Thread(() -> {
                    try {
                        lblActual.setText("Reproduciendo: " + cancionActual.titulo + " - " + cancionActual.artista);
                        player.play();
                        if (timer != null) timer.stop();
                    } catch (Exception e) { e.printStackTrace(); }
                }).start();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void detener() {
        if (player != null) {
            player.close();
            lblActual.setText("Ninguna canción reproduciéndose");
            lblTiempo.setText("00:00 / 00:00");
            if (timer != null) timer.stop();
        }
    }

    private void mostrarInfo(Cancion c) {
        lblActual.setText("Seleccionada: " + c.titulo + " - " + c.artista + " (" + c.genero + ")");
    }

    private String formatoTiempo(int segundos) {
        int min = segundos / 60;
        int sec = segundos % 60;
        return String.format("%02d:%02d", min, sec);
    }


    private void guardarPlaylist() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
            oos.writeObject(playlist);
        } catch (Exception e) { e.printStackTrace(); }
    }


    @SuppressWarnings("unchecked")
    private ArrayList<Cancion> cargarPlaylist() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_PATH))) {
            return (ArrayList<Cancion>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new visualReproductor().setVisible(true));
    }
}
