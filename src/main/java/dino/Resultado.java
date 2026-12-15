package dino;

public class Resultado {
    public String algoritmo;
    public long semilla;
    public double[] mejorPorIteracion;
    public double[] promedioPorIteracion;
    public double[] mejorHistorico;
    public double[] mejorSolucion;
    public double mejorAptitud = Double.NEGATIVE_INFINITY;
    public double segundos;
    public int evaluaciones;

    public Resultado(String algoritmo, long semilla, int iteraciones) {
        this.algoritmo = algoritmo;
        this.semilla = semilla;
        mejorPorIteracion = new double[iteraciones];
        promedioPorIteracion = new double[iteraciones];
        mejorHistorico = new double[iteraciones];
    }

    public double promedioFinal() {
        return promedioPorIteracion[promedioPorIteracion.length - 1];
    }

    public int iteracionAl95() {
        double meta = 0.95 * mejorHistorico[mejorHistorico.length - 1];
        for (int i = 0; i < mejorHistorico.length; i++) {
            if (mejorHistorico[i] >= meta) return i + 1;
        }
        return mejorHistorico.length;
    }
}
