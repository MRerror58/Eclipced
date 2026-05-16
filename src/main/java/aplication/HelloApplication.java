package aplication;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase principal de la aplicacion JavaFX "El Sol Eclipsado".
 * <p>
 * Esta clase extiende {@link Application} y se encarga de inicializar
 * la ventana principal del juego. Carga la interfaz grafica definida
 * en el archivo FXML y la muestra al usuario.
 * </p>
 *
 * @author Juan David Vasquez Cañas
 * @version 1.0
 * @see javafx.application.Application
 */
public class HelloApplication extends Application {

    /**
     * Metodo que JavaFX llama automaticamente al iniciar la aplicacion.
     * <p>
     * Aqui se carga el archivo FXML que define la interfaz grafica,
     * se crea la escena y se configura la ventana principal (Stage)
     * con su titulo y dimensiones.
     * </p>
     *
     * @param stage la ventana principal proporcionada por JavaFX
     * @throws Exception si ocurre un error al cargar el archivo FXML
     */
    @Override
    public void start(Stage stage) throws Exception {
        // Se carga el archivo FXML que contiene la definicion visual de la interfaz
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("/escena.fxml"));

        // Se crea la escena a partir del contenido cargado del FXML
        Scene scene = new Scene(loader.load());

        // Se configura el titulo que aparece en la barra superior de la ventana
        stage.setTitle("El Sol Eclipsado");

        // Se asigna la escena a la ventana y se muestra
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Metodo main que sirve como punto de entrada de la aplicacion.
     * <p>
     * Llama a {@link #launch()} para que JavaFX inicie su ciclo de vida
     * y eventualmente invoque el metodo {@link #start(Stage)}.
     * </p>
     *
     * @param args argumentos de linea de comandos (no se utilizan)
     */
    public static void main(String[] args) {
        // launch() es un metodo heredado de Application que arranca JavaFX
        launch();
    }
}