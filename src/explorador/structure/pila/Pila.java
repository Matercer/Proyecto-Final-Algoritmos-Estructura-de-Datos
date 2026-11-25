package explorador.structure.pila;

import java.util.NoSuchElementException;

public class Pila<T> {
    private NodoPila<T> cima;
    private int tamanio;

    public void apilar(T dato) {
        NodoPila<T> nuevo = new NodoPila<>(dato);
        nuevo.setSiguiente(cima);
        cima = nuevo;
        tamanio++;
    }

    public T desapilar() {
        T dato = verCima();
        cima = cima.getSiguiente();
        tamanio--;
        return dato;
    }

    public T verCima() {
        if (estaVacia()) {
            throw new NoSuchElementException("La pila está vacía");
        }
        return cima.getDato();
    }

    public boolean estaVacia() {
        return cima == null;
    }

    public int getTamanio() {
        return tamanio;
    }
}
