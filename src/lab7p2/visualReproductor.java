/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab7p2;

import javazoom.jl.player.Player;
import java.io.File;
import java.io.FileInputStream;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;

public class visualReproductor extends JFrame {
    private DefaultListModel<Cancion> playlistModel;
    private JList<Cancion> playlistView;
    private JLabel lblActual, portadaLabel, lblTiempo;
    private JButton btnPlay, btnPause, btnResume, btnAdd, btnRemove;
    private JProgressBar progressBar;

    private listaEnlazada playlist;
    private Player player;
    private FileInputStream fis;
    private int songTotalLength;
    private int pauseLocation;
    private Cancion cancionActual;

    private Timer timer;
    private int tiempoActual;
    private int duracionCancion;

    public visualReproductor() {
        setTitle("Reproductor de Música");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Color fondo = new Color(25, 25, 25);
        Color texto = Color.WHITE;

        playlist = new listaEnlazada();
        playlistModel = new DefaultListModel<>();
        playlistView = new JList<>(playlistModel);
        playlistView.setBackground(new Color(40, 40, 40));
        playlistView.setForeground(texto);
        playlistView.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JScrollPane scroll = new JScrollPane(playlistView);
        scroll.getViewport().setBackground(new Color(40, 40, 40));

        lblActual = new JLabel("Ninguna canción reproduciéndose", SwingConstants.CENTER);
        lblActual.setForeground(texto);
        lblActual.setFont(new Font("Segoe UI", Font.BOLD, 16));

        lblTiempo = new JLabel("00:00 / 00:00", SwingConstants.CENTER);
        lblTiempo.setForeground(Color.LIGHT_GRAY);
        lblTiempo.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Portada
        portadaLabel = new JLabel();
        portadaLabel.setHorizontalAlignment(SwingConstants.CENTER);
        portadaLabel.setPreferredSize(new Dimension(300, 300));
        portadaLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        portadaLabel.setIcon(new ImageIcon(new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB)));

        // Barra de tiempo (debajo de la portada)
        progressBar = new JProgressBar(0, 100);
        progressBar.setForeground(new Color(29, 185, 84));
        progressBar.setBackground(new Color(50, 50, 50));
        progressBar.setPreferredSize(new Dimension(300, 15));
        progressBar.setValue(0);

        JPanel portadaPanel = new JPanel(new BorderLayout());
        portadaPanel.setBackground(fondo);
        portadaPanel.add(portadaLabel, BorderLayout.CENTER);
        portadaPanel.add(progressBar, BorderLayout.SOUTH);

        // Botones de control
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

        // Botones de playlist
        btnAdd = crearBoton("Agregar Canción", new Color(29, 185, 84), Color.BLACK);
        btnRemove = crearBoton("Eliminar Canción", new Color(255, 76, 76), Color.BLACK);

        JPanel panelPlaylistBtns = new JPanel(new FlowLayout());
        panelPlaylistBtns.setBackground(fondo);
        panelPlaylistBtns.add(btnAdd);
        panelPlaylistBtns.add(btnRemove);

        // Layout principal
        setLayout(new BorderLayout());
        getContentPane().setBackground(fondo);
        add(lblActual, BorderLayout.NORTH);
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
                if (index >= 0) {
                    mostrarInfo(playlist.obtener(index));
                }
            }
        });
    }

    private JButton crearBoton(String texto, Color fondo, Color letra) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(letra);
        btn.setBackground(fondo);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(140, 40));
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
            JLabel portadaPreview = new JLabel("Sin portada", SwingConstants.CENTER);
            portadaPreview.setPreferredSize(new Dimension(120, 120));
            portadaPreview.setBorder(BorderFactory.createLineBorder(Color.GRAY));

            JButton portadaBtn = new JButton("Elegir portada");
            final String[] rutaPortada = {null};
            portadaBtn.addActionListener(ev -> {
                JFileChooser imgChooser = new JFileChooser();
                imgChooser.setFileFilter(new FileNameExtensionFilter("Imágenes", "jpg", "png"));
                if (imgChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                    rutaPortada[0] = imgChooser.getSelectedFile().getAbsolutePath();
                    portadaPreview.setText("");
                    portadaPreview.setIcon(new ImageIcon(
                            new ImageIcon(rutaPortada[0]).getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH)
                    ));
                }
            });

            JPanel panel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            gbc.gridx = 0; gbc.gridy = 0;
            panel.add(new JLabel("Artista:"), gbc);
            gbc.gridx = 1;
            panel.add(artistaField, gbc);

            gbc.gridx = 0; gbc.gridy = 1;
            panel.add(new JLabel("Género:"), gbc);
            gbc.gridx = 1;
            panel.add(generoField, gbc);

            gbc.gridx = 0; gbc.gridy = 2;
            panel.add(portadaBtn, gbc);
            gbc.gridx = 1;
            panel.add(portadaPreview, gbc);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Información de la canción",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result == JOptionPane.OK_OPTION) {
                Cancion nueva = new Cancion(
                        titulo,
                        artistaField.getText(),
                        generoField.getText(),
                        file.getAbsolutePath(),
                        rutaPortada[0]
                );
                playlist.agregar(nueva);
                playlistModel.addElement(nueva);
            }
        }
    }

    private void eliminarCancion() {
        int index = playlistView.getSelectedIndex();
        if (index >= 0) {
            playlist.eliminar(index);
            playlistModel.remove(index);
            portadaLabel.setIcon(new ImageIcon(new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB)));
            lblActual.setText("Ninguna canción reproduciéndose");
            lblTiempo.setText("00:00");
            progressBar.setValue(0);
            if (timer != null) timer.stop();
        }
    }

    private void reproducir() {
        int index = playlistView.getSelectedIndex();
        if (index >= 0) {
            detener();
            cancionActual = playlist.obtener(index);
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
                        lblActual.setText("Ninguna canción reproduciéndose");
                        if (timer != null) timer.stop();
                        progressBar.setValue(0);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void pausar() {
        try {
            if (player != null) {
                pauseLocation = fis.available();
                player.close();
                if (timer != null) timer.stop();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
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
                        lblActual.setText("Reproduciendo: " + cancionActual.titulo + " - " + cancionActual.artista + " (" + cancionActual.genero + ")");
                        player.play();
                        lblActual.setText("Ninguna canción reproduciéndose");
                        if (timer != null) timer.stop();
                        progressBar.setValue(0);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void detener() {
        if (player != null) {
            player.close();
            lblActual.setText("Ninguna canción reproduciéndose");
            lblTiempo.setText("00:00");
            progressBar.setValue(0);
            if (timer != null) timer.stop();
        }
    }

    private void mostrarInfo(Cancion c) {
        if (c.rutaPortada != null) {
            ImageIcon img = new ImageIcon(c.rutaPortada);
            Image scaled = img.getImage().getScaledInstance(300, 300, Image.SCALE_SMOOTH);
            portadaLabel.setIcon(new ImageIcon(scaled));
        } else {
            portadaLabel.setIcon(new ImageIcon(new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB)));
        }
        lblActual.setText("Seleccionada: " + c.titulo + " - " + c.artista + " (" + c.genero + ")");
    }

    private String formatoTiempo(int segundos) {
        int min = segundos / 60;
        int sec = segundos % 60;
        return String.format("%02d:%02d", min, sec);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new visualReproductor().setVisible(true));
    }
}
