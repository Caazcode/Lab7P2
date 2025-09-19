/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab7p2;

/**
 *
 * @author adrianaguilar
 */

public class listaEnlazada {
    private Nodo cabeza;
    private int size;

    public listaEnlazada() {
        cabeza = null;
        size = 0;
    }

    public void agregar(Cancion c) {
        Nodo nuevo = new Nodo(c);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            Nodo aux = cabeza;
            while (aux.siguiente != null) {
                aux = aux.siguiente;
            }
            aux.siguiente = nuevo;
        }
        size++;
    }

    public void eliminar(int index) {
        if (index < 0 || index >= size) return;

        if (index == 0) {
            cabeza = cabeza.siguiente;
        } else {
            Nodo aux = cabeza;
            for (int i = 0; i < index - 1; i++) {
                aux = aux.siguiente;
            }
            aux.siguiente = aux.siguiente.siguiente;
        }
        size--;
    }

    public Cancion obtener(int index) {
        if (index < 0 || index >= size) return null;
        Nodo aux = cabeza;
        for (int i = 0; i < index; i++) {
            aux = aux.siguiente;
        }
        return aux.dato;
    }

    public int size() {
        return size;
    }
}