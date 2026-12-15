package dino;

import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Graficas {
    public static void aptitud(Resultado r, Path archivoSinExtension) throws IOException {
        String eje = r.algoritmo.equals("GA") ? "Generación" : "Iteración";
        XYChart grafica = new XYChartBuilder().width(900).height(550)
                .title("Evolución de la aptitud (" + r.algoritmo + ")")
                .xAxisTitle(eje).yAxisTitle("Aptitud  f = D + 100·O").build();

        double[] x = numeros(r.mejorPorIteracion.length);
        grafica.addSeries("Mejor de la " + eje.toLowerCase(), x, r.mejorPorIteracion);
        grafica.addSeries("Aptitud promedio", x, r.promedioPorIteracion);
        grafica.addSeries("Mejor histórico", x, r.mejorHistorico);

        BitmapEncoder.saveBitmap(grafica, archivoSinExtension.toString(), BitmapEncoder.BitmapFormat.PNG);
    }

    public static void convergencia(List<Resultado> ga, List<Resultado> pso, Path archivoSinExtension) throws IOException {
        XYChart grafica = new XYChartBuilder().width(900).height(550)
                .title("Convergencia promedio de 5 corridas: GA vs. PSO")
                .xAxisTitle("Generación / iteración").yAxisTitle("Aptitud  f = D + 100·O").build();

        double[] x = numeros(ga.get(0).mejorHistorico.length);
        grafica.addSeries("GA", x, curvaPromedio(ga));
        grafica.addSeries("PSO", x, curvaPromedio(pso));

        BitmapEncoder.saveBitmap(grafica, archivoSinExtension.toString(), BitmapEncoder.BitmapFormat.PNG);
    }

    private static double[] curvaPromedio(List<Resultado> corridas) {
        int n = corridas.get(0).mejorHistorico.length;
        double[] curva = new double[n];
        for (int t = 0; t < n; t++) {
            for (Resultado r : corridas) curva[t] += r.mejorHistorico[t];
            curva[t] /= corridas.size();
        }
        return curva;
    }

    private static double[] numeros(int n) {
        double[] x = new double[n];
        for (int i = 0; i < n; i++) x[i] = i + 1;
        return x;
    }
}
