package dino;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;

public class GameViewerController {
    private static final int Y_SUELO = 270;

    @FXML private HBox botones;
    @FXML private ComboBox<String> comboRed;
    @FXML private TextField campoEscenario;
    @FXML private Canvas lienzo;
    @FXML private Label estado;
    @FXML private TextArea consola;
    @FXML private ImageView graficaGa;
    @FXML private ImageView graficaPso;
    @FXML private ImageView graficaComparacion;

    private Juego juego;
    private RedNeuronal red;
    private double salidaRed;

    @FXML
    private void initialize() {
        comboRed.getItems().addAll("Antes (red aleatoria)", "Después (GA)", "Después (PSO)");
        comboRed.getSelectionModel().select(0);
        cargarGraficas();

        new AnimationTimer() {
            @Override
            public void handle(long ahora) {
                if (juego != null && juego.vivo) {
                    salidaRed = red.predecir(juego.entradas());
                    juego.paso(salidaRed >= 0.5);
                }
                dibujar();
            }
        }.start();
    }

    @FXML
    private void entrenarGa() {
        ejecutarEnHilo(() -> Experimentos.entrenar("GA") + "\n" + Experimentos.antesVsDespues());
    }

    @FXML
    private void entrenarPso() {
        ejecutarEnHilo(() -> Experimentos.entrenar("PSO") + "\n" + Experimentos.antesVsDespues());
    }

    @FXML
    private void compararGaPso() {
        ejecutarEnHilo(Experimentos::compararGaPso);
    }

    @FXML
    private void jugar() {
        try {
            Experimentos.crearRedInicial();
            String[] archivos = {"red_inicial.txt", "mejor_red_ga.txt", "mejor_red_pso.txt"};
            Path archivo = Experimentos.CARPETA.resolve(archivos[comboRed.getSelectionModel().getSelectedIndex()]);
            if (!Files.exists(archivo)) {
                estado.setText("Primero entrena con ese algoritmo.");
                return;
            }
            long semilla = Long.parseLong(campoEscenario.getText().trim());
            red = new RedNeuronal(Experimentos.cargarRed(archivo));
            juego = new Juego(semilla);
            estado.setText("Jugando: " + comboRed.getValue() + ", escenario " + semilla);
        } catch (NumberFormatException e) {
            estado.setText("El escenario debe ser un número, por ejemplo 101.");
        } catch (Exception e) {
            estado.setText("Error: " + e.getMessage());
        }
    }

    private void ejecutarEnHilo(Callable<String> tarea) {
        botones.setDisable(true);
        estado.setText("Trabajando...");
        Thread hilo = new Thread(() -> {
            String texto;
            try {
                texto = tarea.call();
            } catch (Exception e) {
                texto = "ERROR: " + e;
            }
            String resultado = texto;
            Platform.runLater(() -> {
                consola.setText(resultado);
                cargarGraficas();
                estado.setText("Listo. Archivos en la carpeta 'resultados'.");
                botones.setDisable(false);
            });
        });
        hilo.setDaemon(true);
        hilo.start();
    }

    private void cargarGraficas() {
        mostrarImagen(graficaGa, "grafica_aptitud_ga.png");
        mostrarImagen(graficaPso, "grafica_aptitud_pso.png");
        mostrarImagen(graficaComparacion, "grafica_convergencia_ga_vs_pso.png");
    }

    private void mostrarImagen(ImageView vista, String nombre) {
        Path archivo = Experimentos.CARPETA.resolve(nombre);
        if (Files.exists(archivo)) {
            vista.setImage(new Image(archivo.toUri().toString()));
        }
    }

    private void dibujar() {
        GraphicsContext g = lienzo.getGraphicsContext2D();
        double ancho = lienzo.getWidth();

        g.setFill(Color.WHITE);
        g.fillRect(0, 0, ancho, lienzo.getHeight());
        g.setStroke(Color.GRAY);
        g.strokeLine(0, Y_SUELO, ancho, Y_SUELO);

        g.setFill(Color.BLACK);
        g.setFont(Font.font("Monospaced", 14));
        if (juego == null) {
            g.fillText("Elige una red y presiona \"Jugar\".", 20, 40);
            return;
        }

        g.setFill(Color.GREEN);
        for (Juego.Cactus c : juego.cactus) {
            g.fillRect(c.x, Y_SUELO - c.alto, c.ancho, c.alto);
        }

        g.setFill(juego.vivo ? Color.DIMGRAY : Color.RED);
        g.fillRect(Juego.DINO_X, Y_SUELO - juego.dinoY - Juego.DINO_ALTO, Juego.DINO_ANCHO, Juego.DINO_ALTO);

        double[] e = juego.entradas();
        g.setFill(Color.BLACK);
        g.fillText(String.format("Distancia: %.0f   Cactus: %d   Tiempo: %.1f s   Aptitud: %.0f",
                juego.distancia(), juego.cactusSuperados, juego.segundos(), juego.aptitud()), 15, 25);
        g.fillText(String.format("Entradas: %.2f, %.2f, %.2f  ->  salida: %.2f %s",
                e[0], e[1], e[2], salidaRed, salidaRed >= 0.5 ? "(SALTA)" : ""), 15, 45);
        if (!juego.vivo) {
            g.setFont(Font.font("Monospaced", 24));
            g.fillText(juego.pasos >= Juego.LIMITE_PASOS ? "LÍMITE ALCANZADO" : "GAME OVER", ancho / 2 - 90, 130);
        }
    }
}
