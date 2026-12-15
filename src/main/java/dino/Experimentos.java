package dino;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class Experimentos {
    public static final Path CARPETA = Path.of("resultados");
    public static final long SEMILLA_PRINCIPAL = 2026;
    public static final long[] SEMILLAS_CORRIDAS = {1, 2, 3, 4, 5};

    public static String entrenar(String algoritmo) throws IOException {
        Files.createDirectories(CARPETA);
        crearRedInicial();

        Resultado r = algoritmo.equals("GA")
                ? AlgoritmoGenetico.ejecutar(SEMILLA_PRINCIPAL)
                : EnjambreParticulas.ejecutar(SEMILLA_PRINCIPAL);

        String nombre = algoritmo.equals("GA") ? "Generación" : "Iteración";
        StringBuilder texto = new StringBuilder("=== Entrenamiento con " + algoritmo + " ===\n");
        StringBuilder csv = new StringBuilder("iteracion,mejor,promedio,mejor_historico\n");
        for (int i = 0; i < r.mejorPorIteracion.length; i++) {
            texto.append(f("%s %2d | mejor: %8.1f | promedio: %8.1f | mejor histórico: %8.1f%n", nombre, i + 1,
                    r.mejorPorIteracion[i], r.promedioPorIteracion[i], r.mejorHistorico[i]));
            csv.append(f("%d,%.1f,%.1f,%.1f%n", i + 1,
                    r.mejorPorIteracion[i], r.promedioPorIteracion[i], r.mejorHistorico[i]));
        }
        texto.append(f("Tiempo: %.2f s | Evaluaciones: %d | Mejor aptitud: %.1f%n",
                r.segundos, r.evaluaciones, r.mejorAptitud));

        String sufijo = algoritmo.toLowerCase();
        guardarRed(r.mejorSolucion, CARPETA.resolve("mejor_red_" + sufijo + ".txt"));
        Files.writeString(CARPETA.resolve("aptitud_" + sufijo + ".csv"), csv);
        Graficas.aptitud(r, CARPETA.resolve("grafica_aptitud_" + sufijo));
        texto.append("Mejor red guardada en resultados/mejor_red_" + sufijo + ".txt\n");
        return texto.toString();
    }

    public static String antesVsDespues() throws IOException {
        crearRedInicial();
        String[] nombres = {"antes", "despues_ga", "despues_pso"};
        String[] archivos = {"red_inicial.txt", "mejor_red_ga.txt", "mejor_red_pso.txt"};

        StringBuilder texto = new StringBuilder("=== Antes vs. después (partidas 101 a 105) ===\n");
        StringBuilder csv = new StringBuilder("semilla,red,distancia,obstaculos,tiempo_s,aptitud\n");
        for (int k = 0; k < nombres.length; k++) {
            Path archivo = CARPETA.resolve(archivos[k]);
            if (!Files.exists(archivo)) continue;
            double[] theta = cargarRed(archivo);

            double distancia = 0, cactus = 0, tiempo = 0, aptitud = 0;
            for (long semilla : Evaluacion.SEMILLAS_PRUEBA) {
                Juego j = Evaluacion.jugarPartida(theta, semilla);
                csv.append(f("%d,%s,%.1f,%d,%.2f,%.1f%n", semilla, nombres[k],
                        j.distancia(), j.cactusSuperados, j.segundos(), j.aptitud()));
                distancia += j.distancia();
                cactus += j.cactusSuperados;
                tiempo += j.segundos();
                aptitud += j.aptitud();
            }
            int n = Evaluacion.SEMILLAS_PRUEBA.length;
            texto.append(f("%-12s promedio: distancia %7.1f | cactus %5.1f | tiempo %5.1f s | aptitud %8.1f%n",
                    nombres[k], distancia / n, cactus / n, tiempo / n, aptitud / n));
        }
        Files.writeString(CARPETA.resolve("antes_vs_despues.csv"), csv);
        return texto.toString();
    }

    public static String compararGaPso() throws IOException {
        Files.createDirectories(CARPETA);
        List<Resultado> ga = new ArrayList<>();
        List<Resultado> pso = new ArrayList<>();
        for (long semilla : SEMILLAS_CORRIDAS) {
            ga.add(AlgoritmoGenetico.ejecutar(semilla));
        }
        for (long semilla : SEMILLAS_CORRIDAS) {
            pso.add(EnjambreParticulas.ejecutar(semilla));
        }

        StringBuilder texto = new StringBuilder("=== Comparación GA vs. PSO (5 corridas cada uno) ===\n");
        StringBuilder csv = new StringBuilder(
                "algoritmo,semilla,mejor_aptitud,aptitud_promedio_final,iteracion_95,tiempo_s,evaluaciones\n");
        List<Resultado> todas = new ArrayList<>(ga);
        todas.addAll(pso);
        for (Resultado r : todas) {
            csv.append(f("%s,%d,%.1f,%.1f,%d,%.3f,%d%n", r.algoritmo, r.semilla, r.mejorAptitud,
                    r.promedioFinal(), r.iteracionAl95(), r.segundos, r.evaluaciones));
            texto.append(f("%-3s semilla %d: mejor %8.1f | promedio final %8.1f | 95%% en iteración %2d | %.2f s%n",
                    r.algoritmo, r.semilla, r.mejorAptitud, r.promedioFinal(), r.iteracionAl95(), r.segundos));
        }
        Files.writeString(CARPETA.resolve("comparacion_corridas.csv"), csv);

        double[] g = estadisticas(ga);
        double[] p = estadisticas(pso);
        String[] metricas = {"mejor_aptitud", "media_mejor_aptitud_final", "desviacion_estandar_mejor_aptitud",
                "media_aptitud_promedio_final", "media_iteracion_al_95", "media_tiempo_s"};
        String[] titulos = {"Mejor aptitud (de 5 corridas)", "Media de la mejor aptitud", "Desviación estándar",
                "Media aptitud promedio final", "Iteración al 95 % (media)", "Tiempo por corrida (s)"};
        StringBuilder resumen = new StringBuilder("metrica,GA,PSO\n");
        texto.append(f("%n%-32s %10s %10s%n", "Métrica", "GA", "PSO"));
        for (int i = 0; i < metricas.length; i++) {
            resumen.append(f("%s,%.3f,%.3f%n", metricas[i], g[i], p[i]));
            texto.append(f("%-32s %10.1f %10.1f%n", titulos[i], g[i], p[i]));
        }
        Files.writeString(CARPETA.resolve("comparacion_resumen.csv"), resumen);

        Graficas.convergencia(ga, pso, CARPETA.resolve("grafica_convergencia_ga_vs_pso"));
        return texto.toString();
    }

    private static double[] estadisticas(List<Resultado> corridas) {
        int n = corridas.size();
        double[] mejores = new double[n], promedios = new double[n], iteraciones = new double[n], tiempos = new double[n];
        double mejorDeTodas = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < n; i++) {
            Resultado r = corridas.get(i);
            mejores[i] = r.mejorAptitud;
            promedios[i] = r.promedioFinal();
            iteraciones[i] = r.iteracionAl95();
            tiempos[i] = r.segundos;
            mejorDeTodas = Math.max(mejorDeTodas, r.mejorAptitud);
        }
        return new double[]{mejorDeTodas, media(mejores), desviacion(mejores),
                media(promedios), media(iteraciones), media(tiempos)};
    }

    public static double media(double[] v) {
        double suma = 0;
        for (double x : v) suma += x;
        return suma / v.length;
    }

    public static double desviacion(double[] v) {
        double m = media(v);
        double suma = 0;
        for (double x : v) suma += (x - m) * (x - m);
        return Math.sqrt(suma / (v.length - 1));
    }

    public static void crearRedInicial() throws IOException {
        Files.createDirectories(CARPETA);
        Path archivo = CARPETA.resolve("red_inicial.txt");
        if (!Files.exists(archivo)) {
            guardarRed(Evaluacion.vectorAleatorio(new Random(SEMILLA_PRINCIPAL + 1)), archivo);
        }
    }

    public static void guardarRed(double[] theta, Path archivo) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (double valor : theta) sb.append(valor).append('\n');
        Files.writeString(archivo, sb);
    }

    public static double[] cargarRed(Path archivo) throws IOException {
        List<String> lineas = Files.readAllLines(archivo);
        double[] theta = new double[RedNeuronal.NUM_PARAMETROS];
        for (int i = 0; i < theta.length; i++) {
            theta[i] = Double.parseDouble(lineas.get(i).trim());
        }
        return theta;
    }

    private static String f(String formato, Object... valores) {
        return String.format(Locale.US, formato, valores);
    }

    public static void main(String[] args) throws IOException {
        System.out.println(entrenar("GA"));
        System.out.println(entrenar("PSO"));
        System.out.println(antesVsDespues());
        System.out.println(compararGaPso());
        System.out.println("Archivos guardados en la carpeta 'resultados'.");
    }
}
