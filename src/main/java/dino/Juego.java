package dino;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Juego {
    public static final int ANCHO_PANTALLA = 800;
    public static final int DINO_X = 50;
    public static final int DINO_ANCHO = 40;
    public static final int DINO_ALTO = 40;
    public static final double GRAVEDAD = 1.0;
    public static final double IMPULSO_SALTO = 16.0;
    public static final double VELOCIDAD_INICIAL = 6.0;
    public static final double VELOCIDAD_MAXIMA = 14.0;
    public static final double ACELERACION = 0.002;
    public static final int ALTURA_MAX_CACTUS = 50;
    public static final int LIMITE_PASOS = 5000;
    public static final double RANGO_VISION = 300.0;

    public static class Cactus {
        public double x;
        public int ancho;
        public int alto;
        public boolean superado = false;

        Cactus(double x, int ancho, int alto) {
            this.x = x;
            this.ancho = ancho;
            this.alto = alto;
        }
    }

    private final Random azar;
    public double dinoY = 0;
    public double dinoVy = 0;
    public double velocidad = VELOCIDAD_INICIAL;
    public List<Cactus> cactus = new ArrayList<>();
    public boolean vivo = true;
    public int pasos = 0;
    public double distanciaPx = 0;
    public int cactusSuperados = 0;

    public Juego(long semilla) {
        azar = new Random(semilla);
        cactus.add(nuevoCactus(ANCHO_PANTALLA));
    }

    private Cactus nuevoCactus(double x) {
        int cuantos = 1 + azar.nextInt(3);
        int alto = 30 + azar.nextInt(ALTURA_MAX_CACTUS - 30 + 1);
        return new Cactus(x, cuantos * 17, alto);
    }

    public void paso(boolean saltar) {
        if (!vivo) return;

        if (saltar && dinoY <= 0) {
            dinoVy = IMPULSO_SALTO;
        }

        dinoY += dinoVy;
        dinoVy -= GRAVEDAD;
        if (dinoY <= 0) {
            dinoY = 0;
            dinoVy = 0;
        }

        for (Cactus c : cactus) {
            c.x -= velocidad;
            if (!c.superado && c.x + c.ancho < DINO_X) {
                c.superado = true;
                cactusSuperados++;
            }
        }
        cactus.removeIf(c -> c.x + c.ancho < 0);

        Cactus ultimo = cactus.isEmpty() ? null : cactus.get(cactus.size() - 1);
        double separacionMinima = 250 + velocidad * 10;
        if (ultimo == null || ultimo.x < ANCHO_PANTALLA - separacionMinima) {
            double hueco = 200 + azar.nextInt(350);
            double x = (ultimo == null) ? ANCHO_PANTALLA
                    : Math.max(ANCHO_PANTALLA, ultimo.x + ultimo.ancho + hueco);
            cactus.add(nuevoCactus(x));
        }

        for (Cactus c : cactus) {
            boolean chocanEnX = DINO_X < c.x + c.ancho && DINO_X + DINO_ANCHO > c.x;
            boolean chocanEnY = dinoY < c.alto;
            if (chocanEnX && chocanEnY) {
                vivo = false;
            }
        }

        distanciaPx += velocidad;
        velocidad = Math.min(VELOCIDAD_MAXIMA, velocidad + ACELERACION);
        pasos++;
        if (pasos >= LIMITE_PASOS) vivo = false;
    }

    public double[] entradas() {
        Cactus siguiente = null;
        for (Cactus c : cactus) {
            if (c.x + c.ancho >= DINO_X) {
                siguiente = c;
                break;
            }
        }
        double distancia = (siguiente == null) ? ANCHO_PANTALLA
                : Math.max(0, siguiente.x - (DINO_X + DINO_ANCHO));
        double altura = (siguiente == null) ? 0 : siguiente.alto;

        double x1 = Math.min(1.0, distancia / RANGO_VISION);
        double x2 = altura / ALTURA_MAX_CACTUS;
        double x3 = velocidad / VELOCIDAD_MAXIMA;
        return new double[]{x1, x2, x3};
    }

    public double distancia() {
        return distanciaPx / 10.0;
    }

    public double aptitud() {
        return distancia() + 100.0 * cactusSuperados;
    }

    public double segundos() {
        return pasos / 60.0;
    }
}
