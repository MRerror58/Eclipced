package aplication;

/**
 * Clase lanzadora de la aplicacion "El Sol Eclipsado".
 * <p>
 * Esta clase simplemente delega la ejecucion a
 * {@link HelloApplication#main(String[])}.
 * </p>
 *
 * @author Juan David Vasquez Cañas
 * @version 1.0
 * @see HelloApplication
 */
public class Launcher {

    /**
     * Punto de entrada principal de la aplicacion.
     * <p>
     * Delega la ejecucion al metodo main de {@link HelloApplication},
     * que a su vez inicia el ciclo de vida de JavaFX.
     * </p>
     *
     * @param args argumentos de linea de comandos (se pasan directamente a HelloApplication)
     */
    public static void main(String[] args) {
        // Se delega la ejecucion a HelloApplication para que JavaFX arranque
        HelloApplication.main(args);
    }
}