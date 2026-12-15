package dino;

import java.util.Random;

public class EnjambreParticulas {
    public static final int PARTICULAS = 30;
    public static final int ITERACIONES = 30;
    public static final double INERCIA = 0.7;
    public static final double C1 = 1.5;
    public static final double C2 = 1.5;
    public static final double VEL_INICIAL = 0.1;
    public static final double VEL_MAXIMA = 1.0;

    public static Resultado ejecutar(long semilla) {
        long inicio = System.nanoTime();
        Random azar = new Random(semilla);
        int d = RedNeuronal.NUM_PARAMETROS;
        Resultado r = new Resultado("PSO", semilla, ITERACIONES);

        double[][] x = new double[PARTICULAS][];
        double[][] v = new double[PARTICULAS][d];
        double[][] pBest = new double[PARTICULAS][];
        double[] pBestAptitud = new double[PARTICULAS];
        for (int i = 0; i < PARTICULAS; i++) {
            x[i] = Evaluacion.vectorAleatorio(azar);
            for (int k = 0; k < d; k++) {
                v[i][k] = (azar.nextDouble() * 2 - 1) * VEL_INICIAL;
            }
            pBestAptitud[i] = Double.NEGATIVE_INFINITY;
        }
        double[] gBest = null;
        double gBestAptitud = Double.NEGATIVE_INFINITY;

        for (int t = 0; t < ITERACIONES; t++) {
            double suma = 0;
            double mejorDeLaIteracion = Double.NEGATIVE_INFINITY;
            for (int i = 0; i < PARTICULAS; i++) {
                double apt = Evaluacion.aptitud(x[i]);
                r.evaluaciones++;
                suma += apt;
                mejorDeLaIteracion = Math.max(mejorDeLaIteracion, apt);

                if (apt > pBestAptitud[i]) {
                    pBestAptitud[i] = apt;
                    pBest[i] = x[i].clone();
                }
                if (apt > gBestAptitud) {
                    gBestAptitud = apt;
                    gBest = x[i].clone();
                }
            }

            r.mejorAptitud = gBestAptitud;
            r.mejorSolucion = gBest.clone();
            r.mejorPorIteracion[t] = mejorDeLaIteracion;
            r.promedioPorIteracion[t] = suma / PARTICULAS;
            r.mejorHistorico[t] = gBestAptitud;

            if (t == ITERACIONES - 1) break;

            for (int i = 0; i < PARTICULAS; i++) {
                for (int k = 0; k < d; k++) {
                    double r1 = azar.nextDouble();
                    double r2 = azar.nextDouble();
                    double nuevaV = INERCIA * v[i][k]
                            + C1 * r1 * (pBest[i][k] - x[i][k])
                            + C2 * r2 * (gBest[k] - x[i][k]);
                    v[i][k] = Math.max(-VEL_MAXIMA, Math.min(VEL_MAXIMA, nuevaV));
                    x[i][k] = Evaluacion.recortar(x[i][k] + v[i][k]);
                }
            }
        }

        r.segundos = (System.nanoTime() - inicio) / 1e9;
        return r;
    }
}
