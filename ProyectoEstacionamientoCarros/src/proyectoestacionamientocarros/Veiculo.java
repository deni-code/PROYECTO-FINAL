/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectoestacionamientocarros;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 *
 * @author devig
 */
class Vehiculo {

    private String placa;
    private String formaPago;
    private String reserva;
    private String horario;
    private int tiempo;
    private double montoBase;
    private double montoTotal;
    private LocalDateTime horaEntrada;

    private static final double IVA = 0.13;

    public Vehiculo(String placa, String formaPago, String reserva, int tiempo, double tarifaUnitaria, String horario) {
        if (placa == null || placa.isBlank()) {
            throw new IllegalArgumentException("La placa no puede estar vacía.");

        }
        this.placa = placa.trim().toUpperCase();
        this.formaPago = formaPago;
        this.reserva = reserva;
        this.tiempo = Math.max(1, tiempo);
        this.horario = horario;
        this.horaEntrada = LocalDateTime.now();
        this.montoBase = tarifaUnitaria * this.tiempo;
        this.montoTotal = this.montoBase * (1 + IVA);
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getFormaPago() {
        return formaPago;
    }

    public void setFormaPago(String formaPago) {
        this.formaPago = formaPago;
    }

    public String getReserva() {
        return reserva;
    }

    public void setReserva(String reserva) {
        this.reserva = reserva;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public int getTiempo() {
        return tiempo;
    }

    public void setTiempo(int tiempo) {
        this.tiempo = tiempo;
    }

    public double getMontoBase() {
        return montoBase;
    }

    public void setMontoBase(double montoBase) {
        this.montoBase = montoBase;
    }

    public double getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(double montoTotal) {
        this.montoTotal = montoTotal;
    }

    public LocalDateTime getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(LocalDateTime horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    @Override
    public int hashCode() {
        int hash = 3;
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Vehiculo other = (Vehiculo) obj;
        if (this.tiempo != other.tiempo) {
            return false;
        }
        if (Double.doubleToLongBits(this.montoBase) != Double.doubleToLongBits(other.montoBase)) {
            return false;
        }
        if (Double.doubleToLongBits(this.montoTotal) != Double.doubleToLongBits(other.montoTotal)) {
            return false;
        }
        if (!Objects.equals(this.placa, other.placa)) {
            return false;
        }
        if (!Objects.equals(this.formaPago, other.formaPago)) {
            return false;
        }
        if (!Objects.equals(this.reserva, other.reserva)) {
            return false;
        }
        if (!Objects.equals(this.horario, other.horario)) {
            return false;
        }
        return Objects.equals(this.horaEntrada, other.horaEntrada);
    }

    @Override
    public String toString() {
        return "Vehiculo{" + "placa=" + placa + ", formaPago=" + formaPago + ", reserva=" + reserva + ", horario=" + horario + ", tiempo=" + tiempo + ", montoBase=" + montoBase + ", montoTotal=" + montoTotal + ", horaEntrada=" + horaEntrada + '}';
    }
    
}
