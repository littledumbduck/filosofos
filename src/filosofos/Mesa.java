package filosofos;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Semaphore;

public class Mesa {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private final Semaphore[] palillos;
    private final String[] nombres;

    public Mesa(String[] nombres) {
        this.nombres = nombres;
        this.palillos = new Semaphore[nombres.length];
        for (int i = 0; i < palillos.length; i++) {
            // 1 permiso = palillo libre; true = cola de espera FIFO (justa)
            palillos[i] = new Semaphore(1, true);
        }
    }

    public int getNumeroPalillos() {
        return palillos.length;
    }

    public Semaphore getPalillo(int indice) {
        return palillos[indice];
    }

    public String getNombre(int indice) {
        return nombres[indice];
    }


    // Imprime un mensaje con marca de tiempo. Es synchronized para que las
    //líneas de distintos hilos no se mezclen en la consola.

    public synchronized void log(String mensaje) {
        System.out.println("[" + LocalTime.now().format(HORA) + "] " + mensaje);
    }
}
