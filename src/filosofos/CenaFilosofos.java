package filosofos;

/**
 * Programa principal: El Problema de la Cena de los Filósofos.
 *
 * Crea la mesa con 5 palillos (5 semáforos) y lanza 5 hilos, uno por filósofo.
 * Al terminar muestra un resumen que permite verificar que:
 *   - todos los filósofos han comido (no hay inanición), y
 *   - el programa termina (no hay interbloqueo).
 *
 * Uso: java filosofos.CenaFilosofos [comidasPorFilosofo] [tiempoMaxMs]
 *      (por defecto: 5 comidas, 1000 ms)
 */
public class CenaFilosofos {

    private static final String[] NOMBRES = {
        "Platón", "Aristóteles", "Sócrates", "Voltaire", "Descartes"
    };

    public static void main(String[] args) throws InterruptedException {
        int comidas = args.length > 0 ? Integer.parseInt(args[0]) : 5;
        int tiempoMax = args.length > 1 ? Integer.parseInt(args[1]) : 1000;

        Mesa mesa = new Mesa(NOMBRES);
        int n = NOMBRES.length;

        Filosofo[] filosofos = new Filosofo[n];
        Thread[] hilos = new Thread[n];

        mesa.log("=== Comienza la cena: " + n + " filósofos, " + comidas + " comidas cada uno ===");

        // Cada filósofo es un hilo independiente
        for (int i = 0; i < n; i++) {
            filosofos[i] = new Filosofo(i, mesa, comidas, tiempoMax);
            hilos[i] = new Thread(filosofos[i], "Filosofo-" + i);
        }
        for (Thread h : hilos) {
            h.start();
        }

        // El hilo principal espera a que todos terminen
        for (Thread h : hilos) {
            h.join();
        }

        mesa.log("=== Fin de la cena ===");
        System.out.println();
        System.out.println("RESUMEN");
        System.out.println("-----------------------------------------------------------------");
        System.out.printf("%-28s %8s %14s %14s%n", "Filósofo", "Comidas", "Espera media", "Espera máx.");
        for (Filosofo f : filosofos) {
            long media = f.getComidasRealizadas() == 0 ? 0 : f.getEsperaTotalMs() / f.getComidasRealizadas();
            System.out.printf("%-28s %8d %11d ms %11d ms%n",
                    f.getId() + " - " + NOMBRES[f.getId()],
                    f.getComidasRealizadas(), media, f.getEsperaMaximaMs());
        }
        System.out.println("-----------------------------------------------------------------");
        System.out.println("Todos los filósofos han comido y el programa ha terminado:");
        System.out.println("sin interbloqueo y sin inanición.");
    }
}
