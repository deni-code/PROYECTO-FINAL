/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectoestacionamientocarros;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author devig
 */
class Piso {
    private final int numeroPiso;
    private final Vehiculo[] espacios;

    public Piso(int numeroPiso, int capacidadMaxima) {
        this.numeroPiso = numeroPiso;
        this.espacios = new Vehiculo[capacidadMaxima];
    }

    public boolean estacionar(Vehiculo vehiculo) {
        for (int i = 0; i < espacios.length; i++) {
            if (espacios[i] == null) {
                espacios[i] = vehiculo;
                return true;
            }
        }
        return false;
    }

    public boolean liberar(String placa) {
        for (int i = 0; i < espacios.length; i++) {
            if (espacios[i] != null && espacios[i].getPlaca().equalsIgnoreCase(placa)) {
                espacios[i] = null;
                return true;
            }
        }
        return false;
    }

    public boolean existePlaca(String placa) {
        for (Vehiculo v : espacios) {
            if (v != null && v.getPlaca().equalsIgnoreCase(placa)) {
                return true;
            }
        }
        return false;
    }

    public int getNumeroPiso() {
        return numeroPiso;
    }

    public int getCapacidaMaxima() {
        return espacios.length;
    }

    public int getEspaciosOcupados() {
        int ocupados = 0;
        for (Vehiculo v : espacios) {
            if (v != null) {
                ocupados++;
            }
        }
        return ocupados;
    }

    public Vehiculo[] getEspacios() {
        return espacios;
    }
}