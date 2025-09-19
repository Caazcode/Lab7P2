/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab7p2;

/**
 *
 * @author adrianaguilar
 */
public class Nodo {
    public Cancion dato;
    public Nodo siguiente;

    public Nodo(Cancion dato) {
        this.dato = dato;
        this.siguiente = null;
    }
}
