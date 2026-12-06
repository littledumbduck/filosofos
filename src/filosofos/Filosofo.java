package filosofos;

import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Un filósofo es un hilo independiente (implementa Runnable) que alterna
 * entre PENSAR y COMER un número determinado de veces.
 *
 * El filósofo i tiene:
 *   - a su izquierda el palillo i
 *   - a su derecha  el palillo (i + 1) % N
 *
 * PREVENCIÓN DEL INTERBLOQUEO (jerarquía de recursos, solución de Dijkstra):
 *   Los palillos se numeran y cada filósofo coge SIEMPRE primero el de número
 *   menor y después el de número mayor. Así nunca se forma una espera circular
 *   (todos con un palillo esperando el siguiente), que es una de las cuatro
 *   condiciones necesarias de Coffman para el interbloqueo. En la práctica,
 *   los filósofos 0..N-2 cogen izquierda -> derecha, y el último (N-1) coge
 *   derecha -> izquierda, rompiendo la simetría.
 *
 * PREVENCIÓN DE LA INANICIÓN:
 *   Los semáforos de los palillos son justos (FIFO), por lo que cuando un
 *   filósofo se pone a esperar un palillo, lo obtendrá antes que cualquiera que
 *   llegue después. Además, cada filósofo suelta los palillos tras comer y
 *   pasa a pensar, dando oportunidad a sus vecinos.
 */
public class Filosofo implements Runnable {

    private final int id;
    private final Mesa mesa;
    private final int comidasObjetivo;
    private final int tiempoMaxMs;

    private final int primerPalillo;
    private final int segundoPalillo;

    private int comidasRealizadas = 0;
    private long esperaTotalMs = 0;
    private long esperaMaximaMs = 0;

    public Filosofo(int id, Mesa mesa, int comidasObjetivo, int tiempoMaxMs) {
        this.id = id;
        this.mesa = mesa;
        this.comidasObjetivo = comidasObjetivo;
        this.tiempoMaxMs = tiempoMaxMs;

        int izquierdo = id;
        int derecho = (id + 1) % mesa.getNumeroPalillos();

        // Orden global: primero el palillo de índice menor.
        this.primerPalillo = Math.min(izquierdo, derecho);
        this.segundoPalillo = Math.max(izquierdo, derecho);
    }

    @Override
    public void run() {
        try {
            // Ciclo de vida del filósofo: pensar -> intentar comer -> comer -> soltar
            while (comidasRealizadas < comidasObjetivo) {
                pensar();
                comer();
            }
            mesa.log(nombre() + " ha terminado de cenar ("
                    + comidasRealizadas + " comidas).");
        } catch (InterruptedException e) {
            // Si el hilo es interrumpido, restauramos el flag y terminamos.
            Thread.currentThread().interrupt();
            mesa.log(nombre() + " ha sido interrumpido.");
        }
    }

    /** Estado PENSANDO: no usa ningún recurso compartido. */
    private void pensar() throws InterruptedException {
        mesa.log(nombre() + " está PENSANDO.");
        dormirAleatorio();
    }

    /**
     * Estado INTENTANDO COMER -> COMIENDO.
     * Adquiere los dos semáforos en orden fijo, come y los libera.
     */
    private void comer() throws InterruptedException {
        Semaphore primero = mesa.getPalillo(primerPalillo);
        Semaphore segundo = mesa.getPalillo(segundoPalillo);

        mesa.log(nombre() + " tiene hambre e INTENTA COMER (necesita palillos "
                + primerPalillo + " y " + segundoPalillo + ").");
        long inicioEspera = System.currentTimeMillis();

        primero.acquire();                 // bloquea hasta que el palillo esté libre
        try {
            mesa.log(nombre() + " ha cogido el palillo " + primerPalillo + ".");
            segundo.acquire();
            try {
                long espera = System.currentTimeMillis() - inicioEspera;
                esperaTotalMs += espera;
                esperaMaximaMs = Math.max(esperaMaximaMs, espera);
                comidasRealizadas++;

                mesa.log(nombre() + " ha cogido el palillo " + segundoPalillo
                        + " y está COMIENDO (comida " + comidasRealizadas
                        + "/" + comidasObjetivo + ", esperó " + espera + " ms).");
                dormirAleatorio();
            } finally {
                segundo.release();         // liberar SIEMPRE, incluso si hay excepción
            }
        } finally {
            primero.release();
        }
        mesa.log(nombre() + " ha terminado de comer y suelta los palillos "
                + primerPalillo + " y " + segundoPalillo + ".");
    }

    private void dormirAleatorio() throws InterruptedException {
        Thread.sleep(ThreadLocalRandom.current().nextInt(tiempoMaxMs / 4, tiempoMaxMs + 1));
    }

    private String nombre() {
        return "Filósofo " + id + " (" + mesa.getNombre(id) + ")";
    }

    public int getId() { return id; }
    public int getComidasRealizadas() { return comidasRealizadas; }
    public long getEsperaTotalMs() { return esperaTotalMs; }
    public long getEsperaMaximaMs() { return esperaMaximaMs; }
}
