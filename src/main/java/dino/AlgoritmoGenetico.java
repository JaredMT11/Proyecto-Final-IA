package dino;

import java.util.Random;

public class AlgoritmoGenetico {
    public static final int POBLACION = 30;
    public static final int GENERACIONES = 30;
    public static final int TAMANO_TORNEO = 3;
    public static final double PROB_CRUCE = 0.8;
    public static final double PROB_MUTACION = 0.1;
    public static final double SIGMA_MUTACION = 0.5;

    public static Resultado ejecutar(long semilla) {
        long inicio = System.nanoTime();
        Random azar = new Random(semilla);
        Resultado r = new Resultado("GA", semilla, GENERACIONES);

        double[][] poblacion = new double[POBLACION][];
        for (int i = 0; i < POBLACION; i++) {
            poblacion[i] = Evaluacion.vectorAleatorio(azar);
        }

        for (int g = 0; g < GENERACIONES; g++) {
            double[] aptitudes = new double[POBLACION];
            int mejor = 0;
            double suma = 0;
            for (int i = 0; i < POBLACION; i++) {
                aptitudes[i] = Evaluacion.aptitud(poblacion[i]);
                r.evaluaciones++;
                suma += aptitudes[i];
                if (aptitudes[i] > aptitudes[mejor]) mejor = i;
            }

            if (aptitudes[mejor] > r.mejorAptitud) {
                r.mejorAptitud = aptitudes[mejor];
                r.mejorSolucion = poblacion[mejor].clone();
            }
            r.mejorPorIteracion[g] = aptitudes[mejor];
            r.promedioPorIteracion[g] = suma / POBLACION;
            r.mejorHistorico[g] = r.mejorAptitud;

            if (g == GENERACIONES - 1) break;

            double[][] nueva = new double[POBLACION][];
            nueva[0] = poblacion[mejor].clone();
            int n = 1;

            while (n < POBLACION) {
                double[] p1 = torneo(poblacion, aptitudes, azar);
                double[] p2 = torneo(poblacion, aptitudes, azar);
                double[] h1 = p1.clone();
                double[] h2 = p2.clone();

                if (azar.nextDouble() < PROB_CRUCE) {
                    double a = azar.nextDouble();
                    for (int k = 0; k < h1.length; k++) {
                        h1[k] = a * p1[k] + (1 - a) * p2[k];
                        h2[k] = (1 - a) * p1[k] + a * p2[k];
                    }
                }

                mutar(h1, azar);
                mutar(h2, azar);

                nueva[n++] = h1;
                if (n < POBLACION) nueva[n++] = h2;
            }
            poblacion = nueva;
        }

        r.segundos = (System.nanoTime() - inicio) / 1e9;
        return r;
    }

    private static double[] torneo(double[][] poblacion, double[] aptitudes, Random azar) {
        int ganador = azar.nextInt(poblacion.length);
        for (int i = 1; i < TAMANO_TORNEO; i++) {
            int rival = azar.nextInt(poblacion.length);
            if (aptitudes[rival] > aptitudes[ganador]) ganador = rival;
        }
        return poblacion[ganador];
    }

    private static void mutar(double[] individuo, Random azar) {
        for (int k = 0; k < individuo.length; k++) {
            if (azar.nextDouble() < PROB_MUTACION) {
                double e = azar.nextGaussian() * SIGMA_MUTACION;
                individuo[k] = Evaluacion.recortar(individuo[k] + e);
            }
        }
    }
}
