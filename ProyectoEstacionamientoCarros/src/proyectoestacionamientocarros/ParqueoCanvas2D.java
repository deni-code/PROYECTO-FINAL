/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectoestacionamientocarros;
import java.awt.*;
import javax.swing.*;
/**
 *
 * @author devig
 */
class ParqueoCanvas2D extends JPanel {
   private final Parqueo parqueo;
    private int carX = 35;
    private int direction = 4;
    private Color accentColor = new Color(245, 184, 46); // Amarillo vial por defecto
    private final Timer timer;

    public ParqueoCanvas2D(Parqueo parqueo) {
        this.parqueo = parqueo;
        setBackground(new Color(28, 33, 40));
        // Temporizador que mueve el vehículo de vigilancia/acceso por el carril
        timer = new Timer(55, e -> moverVehiculoCarril());
        timer.start();
    }

    private void moverVehiculoCarril() {
        int w = getWidth();
        if (w <= 100) {
            return;
        }
        carX += direction;
        if (carX <= 25 || carX + 54 >= w - 25) {
            direction = -direction;
        }
        repaint();
    }

    public void setAnimationDelay(int delayMs) {
        timer.setDelay(Math.max(10, delayMs));
    }

    public Color getAccentColor() {
        return accentColor;
    }

    public void setAccentColor(Color accentColor) {
        this.accentColor = accentColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Fondo de asfalto interior
        g2.setColor(new Color(38, 44, 52));
        g2.fillRoundRect(14, 26, Math.max(120, w - 28), Math.max(120, h - 40), 14, 14);

        // Carril superior con línea amarilla discontinua animada
        int laneY = 48;
        g2.setColor(new Color(24, 28, 34));
        g2.fillRect(22, laneY - 12, Math.max(80, w - 44), 34);

        g2.setColor(accentColor);
        for (int x = 30; x < w - 40; x += 28) {
            g2.fillRect(x, laneY + 3, 14, 3);
        }

        // Dibuja el vehículo animado circulando por el carril
        g2.setColor(accentColor);
        g2.fillRoundRect(carX, laneY - 7, 50, 22, 8, 8);
        g2.setColor(Color.BLACK);
        g2.fillRect(carX + 10, laneY - 4, 26, 16); // Parabrisas/techo
        g2.drawRoundRect(carX, laneY - 7, 50, 22, 8, 8);

        // Dibuja los pisos y cada cajón de parqueo según tu objeto Parqueo
        if (!parqueo.estaConfigurado()) {
            g2.setColor(Color.WHITE);
            g2.drawString("Parqueo sin pisos configurados", 35, 115);
            return;
        }

        Piso[] pisos = parqueo.getPisos();
        int startY = 92;
        int pisoHeight = Math.max(68, (h - startY - 24) / pisos.length);

        for (int i = 0; i < pisos.length; i++) {
            Piso piso = pisos[i];
            int y = startY + (i * pisoHeight);

            // Etiqueta de piso
            g2.setColor(accentColor);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString("PISO " + piso.getNumeroPiso() + " (" + piso.getEspaciosOcupados() + "/" + piso.getCapacidaMaxima() + ")", 26, y + 14);

            Vehiculo[] espacios = piso.getEspacios();
            int cols = espacios.length;
            int slotWidth = Math.max(58, (w - 56 - ((cols - 1) * 6)) / cols);
            int slotHeight = Math.max(36, pisoHeight - 26);

            for (int j = 0; j < cols; j++) {
                int x = 26 + j * (slotWidth + 6);
                int slotY = y + 20;
                boolean ocupado = espacios[j] != null;

                // Verde si está libre, rojo si está ocupado
                g2.setColor(ocupado ? new Color(190, 52, 52) : new Color(42, 135, 75));
                g2.fillRoundRect(x, slotY, slotWidth, slotHeight, 8, 8);

                // Líneas blancas de demarcación del cajón
                g2.setColor(Color.WHITE);
                g2.drawRoundRect(x, slotY, slotWidth, slotHeight, 8, 8);

                g2.setFont(new Font("Monospaced", Font.BOLD, 11));
                g2.drawString("E" + (j + 1), x + 6, slotY + 14);
                g2.drawString(ocupado ? espacios[j].getPlaca() : "LIBRE", x + 6, slotY + 29);
            }
        }
    }
} 

