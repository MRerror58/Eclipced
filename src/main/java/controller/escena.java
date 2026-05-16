package controller;
//importaciones de clases y herramientas necesarias para usar componentes gráficos de JavaFX
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Controlador principal del juego "El Sol Eclipsado".
 * <p>
 * Esta clase maneja toda la logica del juego, que consiste en adivinar
 * una palabra secreta letra por letra. Cada error del usuario provoca
 * que el sol se vaya eclipsando progresivamente. Si el usuario comete
 * 5 errores, el sol queda totalmente eclipsado y pierde el juego.
 * </p>
 * <p>
 * El juego tiene dos pantallas:
 * <ul>
 *   <li><b>Pantalla de inicio:</b> donde se ingresa la palabra secreta.</li>
 *   <li><b>Pantalla de juego:</b> donde se adivinan las letras una por una.</li>
 * </ul>
 * </p>
 *
 * @author Equipo de desarrollo
 * @version 1.0
 */
public class escena {

    // ==================== COMPONENTES DE LA INTERFAZ (FXML) ====================
    // Estos campos se conectan automaticamente con los elementos del archivo escena.fxml
    // gracias a la anotacion @FXML. Los nombres deben coincidir con los fx:id del FXML.

    /** Contenedor de la pantalla inicial donde se ingresa la palabra secreta. */
    @FXML
    private VBox pantallaInicio;

    /** Contenedor de la pantalla de juego donde se adivinan las letras. */
    @FXML
    private VBox pantallaJuego;

    /** Campo de texto donde el primer jugador escribe la palabra secreta. */
    @FXML
    private TextField txtPalabraSecreta;

    /** Boton para iniciar el juego despues de ingresar la palabra. */
    @FXML
    private Button btnComenzar;

    /** Boton que permite al jugador usar una ayuda (revela una letra). */
    @FXML
    private Button btnAyuda;

    /** Boton para reiniciar el juego y volver a la pantalla de inicio. */
    @FXML
    private Button btnReiniciar;

    /** Etiqueta que muestra mensajes de estado al jugador (correcto, incorrecto, etc.). */
    @FXML
    private Label lblMensaje;

    /** Etiqueta que muestra la cantidad de intentos restantes. */
    @FXML
    private Label lblIntentos;

    /** Etiqueta que muestra la cantidad de ayudas disponibles. */
    @FXML
    private Label lblAyudas;

    /** Contenedor horizontal donde se colocan las casillas de cada letra. */
    @FXML
    private HBox contenedorLetras;

    /** ImageView que muestra la imagen del sol (se va eclipsando con cada error). */
    @FXML
    private ImageView imgSol;

    // ==================== VARIABLES DE ESTADO DEL JUEGO ====================

    /** La palabra que el jugador debe adivinar, almacenada en minusculas. */
    private String palabraSecreta = "";

    /** Lista de campos de texto, uno por cada letra de la palabra secreta. */
    private final List<TextField> campos = new ArrayList<>();

    /** Contador de errores acumulados del jugador. Maximo permitido: 5. */
    private int errores = 0;

    /** Cantidad de ayudas disponibles. Inicia en 3. */
    private int ayudas = 3;

    /** Bandera que indica si el juego ya termino (por victoria o derrota). */
    private boolean juegoTerminado = false;

    // ==================== METODOS DE UTILIDAD PARA LETRAS ====================

    /**
     * Verifica si la palabra secreta contiene la letra proporcionada.
     * <p>
     * Antes de comparar, normaliza la letra para ignorar acentos y mayusculas.
     * Por ejemplo, si la palabra es "murcielago" y se ingresa "E" o "é",
     * ambas se consideran como coincidencia con la "e" de la palabra.
     * </p>
     *
     * @param letra la letra ingresada por el jugador
     * @return {@code true} si la palabra secreta contiene esa letra (normalizada),
     *         {@code false} en caso contrario
     */
    private boolean contieneLetra(String letra) {
        // Se normaliza la letra (quitar acentos, pasar a minuscula) antes de buscarla
        return palabraSecreta.contains(normalizarLetra(letra)); //nomalizarLetra()Estadefinidamas abajo
    }

    // ==================== METODOS CONECTADOS AL FXML (ACCIONES DE BOTONES) ====================

    /**
     * Accion del boton "Comenzar". Valida la palabra ingresada e inicia el juego.
     * <p>
     * Se ejecuta cuando el usuario presiona el boton "Comenzar" en la pantalla
     * de inicio. Primero valida que la palabra tenga entre 6 y 12 letras y
     * no contenga espacios ni caracteres especiales. Si es valida, la almacena
     * en minusculas y arranca el juego.
     * </p>
     */
    @FXML
    private void comenzarJuego() {
        // Se obtiene el texto ingresado por el usuario
        String valor = txtPalabraSecreta.getText();

        // Se valida que la palabra cumpla las reglas (6-12 letras, sin espacios)
        if (!palabraValida(valor)) {
            mostrarAlerta("La palabra debe tener entre 6 y 12 letras y no puede tener espacios.");
            return;
        }

        // Se guarda la palabra en minusculas para facilitar las comparaciones
        palabraSecreta = valor.trim().toLowerCase(Locale.ROOT); //trim elimina espacios al inicio y al final del texto

        // Se inicia la logica del juego
        iniciarJuego();
    }

    /**
     * Accion del boton "Ayuda". Revela automaticamente una letra aleatoria.
     * <p>
     * Busca entre las casillas vacias, elige una al azar, y coloca la letra
     * correcta en esa posicion. Luego deshabilita la casilla y reduce el
     * contador de ayudas. Si no quedan ayudas o casillas vacias, muestra
     * un mensaje informativo.
     * </p>
     */
    @FXML
    private void usarAyuda() {
        // Si el juego ya termino, no se hace nada
        if (juegoTerminado) {return;}

        // Si ya no quedan ayudas, se muestra un mensaje y se sale
        if (ayudas <= 0) {
            lblMensaje.setText("Ya no te quedan ayudas.");
            return;
        }

        // Se buscan todas las casillas que aun estan vacias (sin letra)
        List<TextField> vacias = new ArrayList<>(); //array nuevo vacio
        for (TextField campo : campos) {
            if (campo.getText().isEmpty()) {
                vacias.add(campo);
            }
        }

        // Si todas las casillas ya tienen letra, no hay nada que revelar
        if (vacias.isEmpty()) {
            lblMensaje.setText("Ya no hay casillas vacías.");
            return;
        }

        // Se elige una casilla vacia al azar
        int pos = (int) (Math.random() * vacias.size());
        TextField campo = vacias.get(pos);

        // Se busca la posicion de esa casilla para saber que letra le corresponde
        for (int i = 0; i < campos.size(); i++) {
            if (campos.get(i) == campo) {
                // Se obtiene la letra correcta de la palabra secreta en esa posicion
                char letra = palabraSecreta.charAt(i);

                // Se coloca la letra en la casilla y se deshabilita para que no se edite
                campo.setText(String.valueOf(letra));
                campo.setDisable(true);

                // Se reduce el numero de ayudas disponibles
                ayudas--;

                // Se actualizan las etiquetas de la interfaz
                actualizarEtiquetas();

                // Se verifica si con esta ayuda el jugador ya completo toda la palabra
                verificarVictoria();
                return;
            }
        }
    }

    /**
     * Accion del boton "Reiniciar". Restaura el juego a su estado inicial.
     * <p>
     * Limpia todas las variables de estado, elimina las casillas de letras,
     * regresa a la pantalla de inicio y resetea la imagen del sol a su
     * estado completo (sin eclipse).
     * </p>
     */
    @FXML
    private void reiniciarJuego() {
        // Se reinician todas las variables a sus valores por defecto
        palabraSecreta = "";
        errores = 0;
        ayudas = 3;
        juegoTerminado = false;

        // Se limpia el campo de texto y las casillas de letras
        txtPalabraSecreta.clear();
        contenedorLetras.getChildren().clear();
        campos.clear();

        // Se oculta la pantalla de juego
        pantallaJuego.setVisible(false);
        pantallaJuego.setManaged(false);

        // Se muestra la pantalla de inicio
        pantallaInicio.setVisible(true);
        pantallaInicio.setManaged(true);

        // Se limpia el mensaje y se actualizan etiquetas e imagen
        lblMensaje.setText("");
        actualizarEtiquetas();
        imgSol.setImage(null);
    }

    // ==================== LOGICA INTERNA DEL JUEGO ====================

    /**
     * Inicializa el juego creando las casillas de letras y configurando la interfaz.
     * <p>
     * Crea un {@link TextField} por cada letra de la palabra secreta. Cada campo
     * tiene un "listener" que detecta cuando el jugador escribe algo y evalua
     * si la letra ingresada es correcta o incorrecta. Tambien cambia de la
     * pantalla de inicio a la pantalla de juego.
     * </p>
     */
    private void iniciarJuego() {
        // Se reinician contadores
        errores = 0;
        ayudas = 3;
        juegoTerminado = false;

        // Se limpia cualquier contenido previo en el contenedor de letras
        contenedorLetras.getChildren().clear();
        campos.clear();

        // Se crea un campo de texto por cada letra de la palabra secreta
        for (int i = 0; i < palabraSecreta.length(); i++) {
            final int indice = i; // Se guarda el indice en una variable final para usarlo dentro del listener

            // Se crea y configura cada casilla (TextField)
            TextField campo = new TextField();
            campo.setPrefColumnCount(1);  // Ancho preferido: 1 caracter
            campo.setMaxWidth(40);        // Ancho maximo en pixeles

            // Se agrega un "listener" que escucha cada vez que el texto del campo cambia
            // Esto se dispara automaticamente cuando el jugador escribe una letra

            //obs = observado, los otros valores son los anteriores y los posgteriores
            campo.textProperty().addListener((obs, valorAnterior, valorNuevo) -> {
                // Si el juego ya termino, ignorar cualquier cambio
                if (juegoTerminado) {
                    return;
                }

                // Si el campo quedo vacio (el usuario borro), no hacer nada
                if (valorNuevo == null || valorNuevo.isEmpty()) {
                    return;
                }

                // Si el usuario escribio mas de una letra, solo quedarse con la primera
                if (valorNuevo.length() > 1) {
                    campo.setText(valorNuevo.substring(0, 1));
                    return;
                }

                // Verificar que lo escrito sea una letra valida (a-z, acentos, ñ)
                if (!esLetraValida(valorNuevo)) {
                    campo.clear(); // Si no es valida, se borra
                    return;
                }

                // Si paso todas las validaciones, se evalua si la letra es correcta en esa posicion
                evaluarLetra(valorNuevo, campo, indice);
            });

            // Se agrega el campo a la lista y al contenedor visual
            campos.add(campo);
            contenedorLetras.getChildren().add(campo);
        }

        // Se oculta la pantalla de inicio y se muestra la de juego
        pantallaInicio.setVisible(false);
        pantallaInicio.setManaged(false);

        pantallaJuego.setVisible(true);
        pantallaJuego.setManaged(true);

        // Se muestra un mensaje inicial y se actualizan etiquetas e imagen
        lblMensaje.setText("Empieza a adivinar.");
        actualizarEtiquetas();
        actualizarImagen();
    }

    /**
     * Evalua si la letra ingresada por el jugador en una posicion especifica es correcta.
     * <p>
     * Ahora verifica que la letra coincida con el caracter de la palabra secreta
     * en esa misma posicion (indice), ignorando acentos y mayusculas.
     * </p>
     *
     * @param letraIngresada la letra que el jugador escribio
     * @param campo          la casilla donde se escribio
     * @param indice         la posicion de la letra en la palabra (0 a N-1)
     */
    private void evaluarLetra(String letraIngresada, TextField campo, int indice) {
        if (juegoTerminado) {
            return;
        }

        // Obtenemos el caracter correcto de la palabra secreta en esta posicion
        String letraCorrecta = String.valueOf(palabraSecreta.charAt(indice));
        //CharAt() posicion de un string
        //String.valueOf() Convierte en string el resultado

        // Comparamos la letra ingresada con la correcta usando normalizacion (acentos/mayusculas)
        if (mismaLetra(letraIngresada, letraCorrecta)) {
            // ACIERTO: la letra es correcta
            campo.setText(letraIngresada.toLowerCase(Locale.ROOT)); // Se muestra en minuscula
            campo.setDisable(true); // Se deshabilita la casilla para que no se pueda editar
            lblMensaje.setText("Letra correcta.");

            // Se verifica si con esta letra ya se completo toda la palabra
            verificarVictoria();
        } else {
            // ERROR: la letra no esta en la palabra
            errores++; // Se incrementa el contador de errores
            campo.clear(); // Se limpia la casilla para que pueda intentar otra letra
            lblMensaje.setText("Letra incorrecta.");

            // Se actualizan las etiquetas (intentos restantes) y la imagen del sol
            actualizarEtiquetas();
            actualizarImagen();

            // Si llego a 5 errores, el juego termina en derrota
            if (errores >= 5) {
                terminarJuego(false);
            }
        }
    }

    /**
     * Verifica si el jugador ya adivino todas las letras de la palabra.
     * <p>
     * Recorre todas las casillas y si encuentra alguna vacia, significa que
     * aun faltan letras. Si todas estan llenas, el jugador gano.
     * </p>
     */
    private void verificarVictoria() {
        // Se recorre cada casilla para ver si alguna esta vacia
        for (TextField campo : campos) {
            if (campo.getText().isEmpty()) {
                return; // Si hay al menos una vacia, aun no se gana
            }
        }

        // Si llego aqui, todas las casillas tienen letra: el jugador gano
        terminarJuego(true);
    }

    /**
     * Finaliza el juego, ya sea por victoria o por derrota.
     * <p>
     * Deshabilita todas las casillas y el boton de ayuda para que el jugador
     * no pueda seguir interactuando. Muestra un mensaje indicando si gano
     * o perdio, junto con la palabra secreta.
     * </p>
     *
     * @param gano {@code true} si el jugador gano, {@code false} si perdio
     */
    private void terminarJuego(boolean gano) {
        // Se marca el juego como terminado
        juegoTerminado = true;

        // Se deshabilitan todas las casillas de letras
        for (TextField campo : campos) {
            campo.setDisable(true);
        }

        // Se deshabilita el boton de ayuda
        btnAyuda.setDisable(true);

        // Se muestra el mensaje correspondiente segun el resultado
        if (gano) {
            lblMensaje.setText("Ganaste. La palabra era: " + palabraSecreta);
        } else {
            lblMensaje.setText("Perdiste. La palabra era: " + palabraSecreta);
        }
    }

    // ==================== METODOS DE ACTUALIZACION DE LA INTERFAZ ====================

    /**
     * Actualiza las etiquetas de intentos restantes y ayudas disponibles.
     * <p>
     * Tambien controla el estado del boton de ayuda: se deshabilita
     * cuando ya no quedan ayudas.
     * </p>
     */
    private void actualizarEtiquetas() {
        // Se calcula y muestra cuantos intentos quedan (maximo 5 errores)
        lblIntentos.setText("Intentos restantes: " + (5 - errores));

        // Se muestra cuantas ayudas quedan
        lblAyudas.setText("Ayudas restantes: " + ayudas);

        // Se deshabilita o habilita el boton de ayuda segun las ayudas disponibles
        if (ayudas <= 0) {
            btnAyuda.setDisable(true);
        } else {
            btnAyuda.setDisable(false);
        }
    }

    /**
     * Actualiza la imagen del sol segun la cantidad de errores acumulados.
     * <p>
     * Cada nivel de errores muestra una imagen diferente del eclipse solar:
     * <ul>
     *   <li>0 errores: sol completamente visible (sol_100.png)</li>
     *   <li>1 error:  sol 80% visible (sol_80.png)</li>
     *   <li>2 errores: sol 60% visible (sol_60.png)</li>
     *   <li>3 errores: sol 40% visible (sol_40.png)</li>
     *   <li>4 errores: sol 20% visible (sol_20.png)</li>
     *   <li>5 errores: eclipse total (sol_0.png)</li>
     * </ul>
     * </p>
     */
    private void actualizarImagen() {
        String ruta;

        // Se selecciona la imagen correspondiente segun el numero de errores
        switch (errores) {
            case 0 -> ruta = "/imagenes/sol_100.png"; // Sol completo, sin eclipse
            case 1 -> ruta = "/imagenes/sol_80.png";  // Eclipse parcial leve
            case 2 -> ruta = "/imagenes/sol_60.png";  // Eclipse parcial medio
            case 3 -> ruta = "/imagenes/sol_40.png";  // Eclipse significativo
            case 4 -> ruta = "/imagenes/sol_20.png";  // Eclipse casi total
            default -> ruta = "/imagenes/sol_0.png";  // Eclipse total (derrota)
        }

        // Se intenta cargar la imagen desde los recursos del proyecto
        try {
            imgSol.setImage(new Image(getClass().getResourceAsStream(ruta)));
        } catch (Exception e) {
            // Si la imagen no se encuentra, se deja el ImageView sin imagen
            imgSol.setImage(null);
        }
    }

    // ==================== METODOS DE VALIDACION ====================

    /**
     * Valida si el texto proporcionado es una palabra valida para el juego.
     * <p>
     * Una palabra es valida si cumple todas estas condiciones:
     * <ul>
     *   <li>No es {@code null}</li>
     *   <li>No tiene espacios al inicio ni al final</li>
     *   <li>Tiene entre 6 y 12 caracteres</li>
     *   <li>Solo contiene letras (incluyendo acentos y la ñ)</li>
     * </ul>
     * </p>
     *
     * @param texto el texto a validar
     * @return {@code true} si el texto es una palabra valida, {@code false} en caso contrario
     */
    private boolean palabraValida(String texto) {
        // En JavaFX, el texto de un TextField puede ser nulo o vacio.
        // Solo necesitamos limpiar espacios y verificar que cumpla el patron y longitud.
        if (texto == null) return false;

        String limpia = texto.trim();

        // Validamos que sea igual al original (sin espacios internos/laterales)
        // y que cumpla con el patron de letras y longitud (6-12) en una sola expresion.
        return texto.equals(limpia) && limpia.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ]{6,12}$");
    }

    /**
     * Verifica si un texto es exactamente una letra valida.
     * <p>
     * Se considera valida si es un unico caracter que pertenece al
     * alfabeto español (incluyendo acentos y la ñ).
     * </p>
     *
     * @param texto el texto a verificar
     * @return {@code true} si es exactamente una letra valida, {@code false} en caso contrario
     */
    private boolean esLetraValida(String texto) {
        // En este proyecto, el llamador ya garantiza que el texto no es nulo.
        // Confiamos en que la expresion regular valide la letra correctamente.
        return texto.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ]$");
    }

    /**
     * Compara dos letras de forma normalizada para determinar si son iguales.
     * <p>
     * Permite que "a" y "á" se consideren la misma letra, asi como
     * mayusculas y minusculas.
     * </p>
     *
     * @param una  primera letra a comparar
     * @param otra segunda letra a comparar
     * @return {@code true} si ambas letras son equivalentes despues de normalizar
     */
    private boolean mismaLetra(String una, String otra) {
        // Se normalizan ambas letras y se comparan
        return normalizarLetra(una).equals(normalizarLetra(otra));
    }

    /**
     * Normaliza una letra eliminando acentos y convirtiendola a minuscula.
     * <p>
     * Este metodo convierte la letra a minuscula y reemplaza todas las
     * variantes acentuadas (agudas, graves, dieresis) por su version
     * base sin acento. Esto permite comparar letras sin importar si
     * el usuario puso acento o no.
     * </p>
     * <p>
     * Ejemplo: "Á" se convierte en "a", "ë" se convierte en "e".
     * </p>
     *
     * @param letra la letra a normalizar
     * @return la letra en minuscula y sin acentos
     */
    private String normalizarLetra(String letra) {
        // Primero se convierte a minuscula, luego se reemplazan los acentos
        return letra.toLowerCase(Locale.ROOT)
                .replace('á', 'a')  // Acentos agudos
                .replace('é', 'e')
                .replace('í', 'i')
                .replace('ó', 'o')
                .replace('ú', 'u')
                .replace('à', 'a')  // Acentos graves
                .replace('è', 'e')
                .replace('ì', 'i')
                .replace('ò', 'o')
                .replace('ù', 'u')
                .replace('ä', 'a')  // Dieresis
                .replace('ë', 'e')
                .replace('ï', 'i')
                .replace('ö', 'o')
                .replace('ü', 'u');
    }

    // ==================== METODOS DE INTERFAZ (ALERTAS) ====================

    /**
     * Muestra una alerta informativa al usuario con un mensaje personalizado.
     * <p>
     * Se utiliza para notificar errores de validacion, como cuando la palabra
     * ingresada no cumple con las reglas del juego.
     * </p>
     *
     * @param mensaje el texto a mostrar en la ventana de alerta
     */
    private void mostrarAlerta(String mensaje) {
        // Se crea una alerta de tipo INFORMATION
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Aviso");        // Titulo de la ventana de alerta
        alert.setHeaderText(null);       // Sin texto de encabezado
        alert.setContentText(mensaje);   // Se coloca el mensaje en el cuerpo
        alert.showAndWait();             // Se muestra y se espera a que el usuario la cierre
    }
}