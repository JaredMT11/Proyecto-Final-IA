package dino;

import java.util.Random;

public class Evaluacion {
    public static final long[] SEMILLAS_ENTRENAMIENTO = {1, 2, 3};

    public static final long[] SEMILLAS_PRUEBA = {101, 102, 103, 104, 105};

    public static final double LIMITE = 5.0;

    public static double aptitud(double[] theta) {
        double suma = 0;
        for (long semilla : SEMILLAS_ENTRENAMIENTO) {
            suma += jugarPartida(theta, semilla).aptitud();
        }
        return suma / SEMILLAS_ENTRENAMIENTO.length;
    }

    public static Juego jugarPartida(double[] theta, long semilla) {
        RedNeuronal red = new RedNeuronal(theta);
        Juego juego = new Juego(semilla);
        while (juego.vivo) {
            double[] entradas = juego.entradas();
            boolean saltar = red.debeSaltar(entradas);
            juego.paso(saltar);
        }
        return juego;
    }

    public static double[] vectorAleatorio(Random azar) {
        double[] v = new double[RedNeuronal.NUM_PARAMETROS];
        for (int i = 0; i < v.length; i++) {
            v[i] = azar.nextDouble() * 2 - 1;
        }
        return v;
    }

    public static double recortar(double valor) {
        return Math.max(-LIMITE, Math.min(LIMITE, valor));
    }
}
