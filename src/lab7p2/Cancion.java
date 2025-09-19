package lab7p2;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author adrianaguilar
 */
public class Cancion {
    public String titulo;
    public String artista;
    public String genero;
    public String rutaArchivo;
    public String rutaPortada;

    public Cancion(String titulo, String artista, String genero, String rutaArchivo, String rutaPortada) {
        this.titulo = titulo;
        this.artista = artista;
        this.genero = genero;
        this.rutaArchivo = rutaArchivo;
        this.rutaPortada = rutaPortada;
    }

    @Override
    public String toString() {
        return titulo + " - " + artista + " (" + genero + ")";
    }
}

