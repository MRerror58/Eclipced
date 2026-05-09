package controller;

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

public class escena {

    @FXML
    private VBox pantallaInicio;

    @FXML
    private VBox pantallaJuego;

    @FXML
    private TextField txtPalabraSecreta;

    @FXML
    private Button btnComenzar;

    @FXML
    private Button btnAyuda;

    @FXML
    private Button btnReiniciar;

    @FXML
    private Label lblMensaje;

    @FXML
    private Label lblIntentos;

    @FXML
    private Label lblAyudas;

    @FXML
    private HBox contenedorLetras;

    @FXML
    private ImageView imgSol;

    private String palabraSecreta = "";
    private final List<TextField> campos = new ArrayList<>();
    private int errores = 0;
    private int ayudas = 3;
    private boolean juegoTerminado = false;
    private boolean contieneLetra(String letra) {
        return palabraSecreta.contains(normalizarLetra(letra));
    }

    @FXML
    private void comenzarJuego() {
        String valor = txtPalabraSecreta.getText();

        if (!palabraValida(valor)) {
            mostrarAlerta("La palabra debe tener entre 6 y 12 letras y no puede tener espacios.");
            return;
        }

        palabraSecreta = valor.trim().toLowerCase(Locale.ROOT);
        iniciarJuego();
    }

    @FXML
    private void usarAyuda() {
        if (juegoTerminado) {return;} //cuando no se ejecuta

        if (ayudas <= 0) {
            lblMensaje.setText("Ya no te quedan ayudas.");
            return;
        }

        List<TextField> vacias = new ArrayList<>();

        for (TextField campo : campos) {
            if (campo.getText().isEmpty()) {
                vacias.add(campo);
            }
        }

        if (vacias.isEmpty()) {
            lblMensaje.setText("Ya no hay casillas vacías.");
            return;
        }

        int pos = (int) (Math.random() * vacias.size());
        TextField campo = vacias.get(pos);

        for (int i = 0; i < campos.size(); i++) {
            if (campos.get(i) == campo) {
                char letra = palabraSecreta.charAt(i);
                campo.setText(String.valueOf(letra));
                campo.setDisable(true);
                ayudas--;
                actualizarEtiquetas();
                verificarVictoria();
                return;
            }
        }
    }

    @FXML
    private void reiniciarJuego() {
        palabraSecreta = "";
        errores = 0;
        ayudas = 3;
        juegoTerminado = false;

        txtPalabraSecreta.clear();
        contenedorLetras.getChildren().clear();
        campos.clear();

        pantallaJuego.setVisible(false);
        pantallaJuego.setManaged(false);

        pantallaInicio.setVisible(true);
        pantallaInicio.setManaged(true);

        lblMensaje.setText("");
        actualizarEtiquetas();
        actualizarImagen();
    }

    private void iniciarJuego() {
        errores = 0;
        ayudas = 3;
        juegoTerminado = false;

        contenedorLetras.getChildren().clear();
        campos.clear();

        for (int i = 0; i < palabraSecreta.length(); i++) {
            final int indice = i;
            TextField campo = new TextField();
            campo.setPrefColumnCount(1);
            campo.setMaxWidth(40);
            campo.setFocusTraversable(true);

            campo.textProperty().addListener((obs, valorAnterior, valorNuevo) -> {
                if (juegoTerminado) {
                    return;
                }

                if (valorNuevo == null || valorNuevo.isEmpty()) {
                    return;
                }

                if (valorNuevo.length() > 1) {
                    campo.setText(valorNuevo.substring(0, 1));
                    return;
                }

                if (!esLetraValida(valorNuevo)) {
                    campo.clear();
                    return;
                }

                evaluarLetra(valorNuevo, campo);
            });

            campos.add(campo);
            contenedorLetras.getChildren().add(campo);
        }

        pantallaInicio.setVisible(false);
        pantallaInicio.setManaged(false);

        pantallaJuego.setVisible(true);
        pantallaJuego.setManaged(true);

        lblMensaje.setText("Empieza a adivinar.");
        actualizarEtiquetas();
        actualizarImagen();
    }

    private void evaluarLetra(String letraIngresada, TextField campo) {

        if (juegoTerminado) {
            return;
        }

        if (contieneLetra(letraIngresada)) {
            campo.setText(letraIngresada.toLowerCase(Locale.ROOT));
            campo.setDisable(true);
            lblMensaje.setText("Letra correcta.");
            verificarVictoria();
        } else {
            errores++;
            campo.clear();
            lblMensaje.setText("Letra incorrecta.");
            actualizarEtiquetas();
            actualizarImagen();

            if (errores >= 5) {
                terminarJuego(false);
            }
        }
    }

    private void verificarVictoria() {
        for (TextField campo : campos) {
            if (campo.getText().isEmpty()) {
                return;
            }
        }

        terminarJuego(true);
    }

    private void terminarJuego(boolean gano) {
        juegoTerminado = true;

        for (TextField campo : campos) {
            campo.setDisable(true);
        }

        btnAyuda.setDisable(true);

        if (gano) {
            lblMensaje.setText("Ganaste. La palabra era: " + palabraSecreta);
        } else {
            lblMensaje.setText("Perdiste. La palabra era: " + palabraSecreta);
        }
    }

    private void actualizarEtiquetas() {
        lblIntentos.setText("Intentos restantes: " + (5 - errores));
        lblAyudas.setText("Ayudas restantes: " + ayudas);

        if (ayudas <= 0) {
            btnAyuda.setDisable(true);
        } else {
            btnAyuda.setDisable(false);
        }
    }

    private void actualizarImagen() {
        String ruta;

        switch (errores) {
            case 0 -> ruta = "/imagenes/sol_100.png";
            case 1 -> ruta = "/imagenes/sol_80.png";
            case 2 -> ruta = "/imagenes/sol_60.png";
            case 3 -> ruta = "/imagenes/sol_40.png";
            case 4 -> ruta = "/imagenes/sol_20.png";
            default -> ruta = "/imagenes/sol_0.png";
        }

        try {
            imgSol.setImage(new Image(getClass().getResourceAsStream(ruta)));
        } catch (Exception e) {
            imgSol.setImage(null);
        }
    }

    private boolean palabraValida(String texto) {
        if (texto == null) {
            return false;
        }

        String limpia = texto.trim();

        if (!texto.equals(limpia)) {
            return false;
        }

        if (limpia.length() < 6 || limpia.length() > 12) {
            return false;
        }

        return limpia.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ]+$");
    }

    private boolean esLetraValida(String texto) {
        return texto != null && texto.length() == 1 && texto.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ]$");
    }

    private boolean mismaLetra(String una, String otra) {
        return normalizarLetra(una).equals(normalizarLetra(otra));
    }

    private String normalizarLetra(String letra) {
        return letra.toLowerCase(Locale.ROOT)
                .replace('á', 'a')
                .replace('é', 'e')
                .replace('í', 'i')
                .replace('ó', 'o')
                .replace('ú', 'u')
                .replace('à', 'a')
                .replace('è', 'e')
                .replace('ì', 'i')
                .replace('ò', 'o')
                .replace('ù', 'u')
                .replace('ä', 'a')
                .replace('ë', 'e')
                .replace('ï', 'i')
                .replace('ö', 'o')
                .replace('ü', 'u');
    }

    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Aviso");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}