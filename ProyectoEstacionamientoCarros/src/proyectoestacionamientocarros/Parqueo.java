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
public class Parqueo {

   private String nombreParqueo;
    private String ubicacion;
    private Piso[] pisos;
    private double ingresosTotales;
    private static final String CONTRASENA_ADMIN = "admin123";

    // Tarifas base en colones (sin IVA)
    private static final double TARIFA_HORA_NORMAL = 1200.0;
    private static final double TARIFA_DIA_SEMANA = 6500.0;
    private static final double TARIFA_DIA_FIN_SEMANA = 8500.0;
    private static final double TARIFA_MENSUAL_DIURNO = 45000.0;
    private static final double TARIFA_MENSUAL_FULL = 65000.0;

    public Parqueo(String nombreParqueo, String ubicacion, int cantidadPisos, int espaciosPorPiso) {
        this.nombreParqueo = nombreParqueo;
        this.ubicacion = ubicacion;
        this.ingresosTotales = 0;
        configurarEspacios(ubicacion, cantidadPisos, espaciosPorPiso);
    }

    public final void configurarEspacios(String nuevaUbicacion, int cantidadPisos, int espaciosPorPiso) {
        this.ubicacion = nuevaUbicacion;
        this.pisos = new Piso[cantidadPisos];
        for (int i = 0; i < cantidadPisos; i++) {
            this.pisos[i] = new Piso(i + 1, espaciosPorPiso);
        }
    }

    public boolean estaConfigurado() {
        return pisos != null && pisos.length > 0;
    }

    public boolean validarContrasena(String clave) {
        return CONTRASENA_ADMIN.equals(clave);
    }

    private boolean placaYaRegistrada(String placa) {
        if (!estaConfigurado()) return false;
        for (Piso p : pisos) {
            if (p.existePlaca(placa)) {
                return true;
            }
        }
        return false;
    }

    private Vehiculo asignarEspacio(Vehiculo nuevo) {
        if (!estaConfigurado() || placaYaRegistrada(nuevo.getPlaca())) {
            return null;
        }
        for (Piso piso : pisos) {
            if (piso.estacionar(nuevo)) {
                ingresosTotales += nuevo.getMontoTotal();
                return nuevo;
            }
        }
        return null; // Parqueo lleno
    }

    public Vehiculo ingresoVeiculo(String placa, String formaPago, int horas) {
        Vehiculo v = new Vehiculo(placa, formaPago, "Normal (" + horas + "h)", horas, TARIFA_HORA_NORMAL, "Por hora");
        return asignarEspacio(v);
    }

    public Vehiculo registrarReservaDiari(String placa, String formaPago, int dias, boolean finSemana) {
        double tarifa = finSemana ? TARIFA_DIA_FIN_SEMANA : TARIFA_DIA_SEMANA;
        String horario = finSemana ? "Fin de Semana" : "Entre Semana";
        Vehiculo v = new Vehiculo(placa, formaPago, "Diaria (" + dias + "d)", dias, tarifa, horario);
        return asignarEspacio(v);
    }

    public Vehiculo registrarReservaMensual(String placa, String formaPago, int meses, String horario) {
        boolean esFull = horario != null && horario.contains("24/7");
        double tarifa = esFull ? TARIFA_MENSUAL_FULL : TARIFA_MENSUAL_DIURNO;
        Vehiculo v = new Vehiculo(placa, formaPago, "Mensual (" + meses + "m)", meses, tarifa, horario);
        return asignarEspacio(v);
    }

    public boolean registraSalidaVehiculo(String placa) {
        if (!estaConfigurado() || placa == null || placa.isBlank()) {
            return false;
        }
        for (Piso piso : pisos) {
            if (piso.liberar(placa.trim())) {
                return true;
            }
        }
        return false;
    }

    public String obtenerReporteOcupacion() {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================\n");
        sb.append("  REPORTE DE OCUPACIÓN - ").append(nombreParqueo.toUpperCase()).append("\n");
        sb.append("  Ubicación: ").append(ubicacion).append("\n");
        sb.append("==========================================\n\n");

        if (!estaConfigurado()) {
            sb.append("El parqueo aún no tiene pisos configurados.\n");
            return sb.toString();
        }

        int totalCapacidad = 0;
        int totalOcupados = 0;

        for (Piso p : pisos) {
            int cap = p.getCapacidaMaxima();
            int ocu = p.getEspaciosOcupados();
            totalCapacidad += cap;
            totalOcupados += ocu;

            sb.append("PISO ").append(p.getNumeroPiso())
              .append(" -> Ocupados: ").append(ocu).append("/").append(cap)
              .append(" | Libres: ").append(cap - ocu).append("\n");

            Vehiculo[] espacios = p.getEspacios();
            for (int i = 0; i < espacios.length; i++) {
                if (espacios[i] != null) {
                    sb.append("   • Espacio E").append(i + 1).append(": ").append(espacios[i]).append("\n");
                }
            }
            sb.append("\n");
        }

        sb.append("------------------------------------------\n");
        sb.append("Total Espacios: ").append(totalOcupados).append("/").append(totalCapacidad).append("\n");
        sb.append("Ingresos Acumulados (c/IVA): ₡").append(String.format("%.2f", ingresosTotales)).append("\n");
        sb.append("==========================================\n");
        return sb.toString();
    }

    public String getNombreParqueo() {
        return nombreParqueo;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public Piso[] getPisos() {
        return pisos;
    }
}