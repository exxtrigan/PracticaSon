package uvm;

import java.awt.*;

public class HiloRebotador extends Thread {
    private final VentanaMatrizHilos ventana;
    private volatile boolean activo = true;
    private volatile boolean pausa = false;

    public HiloRebotador(VentanaMatrizHilos ventana) {
        this.ventana = ventana;
    }

    public void pausarOContinuar() {
        pausa = !pausa;
        synchronized (this) {
            notifyAll();
        }
    }

    public boolean estaPausado() {
        return pausa;
    }

    public void terminar() {
        activo = false;
        synchronized (this) {
            notifyAll();
        }
        interrupt();
    }

    private void esperarPausa() throws InterruptedException {
        synchronized (this) {
            while (pausa && activo) wait();
        }
    }

    @Override
    public void run() {
        int fila = 0, columna = 0;
        int df = 1, dc = 1;

        while (activo) {
            try {
                esperarPausa();
                if (!activo) break;

                ventana.actualizarCelda(
                        fila, columna, "@", Color.BLACK
                );

                Thread.sleep(200);

                if (!activo) break;

                ventana.actualizarCelda(
                        fila, columna, "-", Color.BLACK
                );

                if (fila + df < 0 || fila + df >= 15) df *= -1;
                if (columna + dc < 0 || columna + dc >= 15) dc *= -1;

                fila += df;
                columna += dc;

            } catch (InterruptedException e) {
                if (!activo) break;
            }
        }
    }
}