package dino;

public class RedNeuronal {
    public static final int NUM_PARAMETROS = 21;

    private final double[] theta;

    public RedNeuronal(double[] theta) {
        if (theta.length != NUM_PARAMETROS) {
            throw new IllegalArgumentException("La red necesita 21 parámetros");
        }
        this.theta = theta;
    }

    public double predecir(double[] x) {
        double salida = theta[20];
        for (int j = 0; j < 4; j++) {
            double suma = theta[16 + j];
            for (int i = 0; i < 3; i++) {
                suma += x[i] * theta[i * 4 + j];
            }
            double h = Math.tanh(suma);
            salida += h * theta[12 + j];
        }
        return 1.0 / (1.0 + Math.exp(-salida));
    }

    public boolean debeSaltar(double[] x) {
        return predecir(x) >= 0.5;
    }
}
