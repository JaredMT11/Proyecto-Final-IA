# Neuroevolución: agente para el juego del dinosaurio (GA y PSO)

Una red neuronal 3-4-1 controla al dinosaurio. Sus 21 pesos y sesgos se optimizan **sin backpropagation**, con un algoritmo genético (GA) y con un enjambre de partículas (PSO), ambos programados a mano.

## Cómo ejecutarlo

Requisitos: **JDK 21 o superior** (JavaFX 23 lo exige) y Maven. NetBeans e IntelliJ ya traen Maven.

1. Abre la carpeta que tiene el `pom.xml` como proyecto. La primera vez Maven descarga las bibliotecas, así que necesitas internet.
2. En NetBeans: clic derecho en el proyecto → Properties → Build → Compile → Java Platform → **JDK 25** (o cualquier 21+).
3. Dale **Run**. Se abre la ventana.

Sin ventana (entrena todo y guarda resultados y gráficas):
```
mvn compile exec:java -Dexec.mainClass=dino.Experimentos
```
Pruebas: `mvn test`

### En la ventana
| Botón | Qué hace |
|---|---|
| Entrenar con GA | 30 individuos × 30 generaciones. Resultados en *Consola*, gráfica en *Gráfica GA* |
| Entrenar con PSO | 30 partículas × 30 iteraciones. Gráfica en *Gráfica PSO* |
| Comparar GA vs PSO | 5 corridas de cada uno, tabla en *Consola* y gráfica en *GA vs PSO* |
| Jugar / reiniciar | El dinosaurio juega con la red elegida (Antes, Después GA o Después PSO) en el escenario indicado |

Para el video: entrena con GA y con PSO, y luego juega el escenario 101 con las tres redes.

## Archivos del código (todo en `src/main/java/dino`)

| Archivo | Qué hace |
|---|---|
| `Juego.java` | El videojuego: física del salto, cactus, choques, entradas de la red y aptitud |
| `RedNeuronal.java` | La red 3-4-1 y su propagación hacia adelante |
| `Evaluacion.java` | Función objetivo: juega 3 partidas con una red y regresa la aptitud promedio |
| `AlgoritmoGenetico.java` | GA: torneo, cruce aritmético, mutación y elitismo |
| `EnjambreParticulas.java` | PSO: velocidades, posiciones, pBest y gBest |
| `Resultado.java` | Guarda la historia de una ejecución (mejor, promedio, mejor histórico, mejor red) |
| `Experimentos.java` | Entrenar, antes vs. después, comparación GA vs. PSO y archivos de resultados |
| `Graficas.java` | Gráficas PNG con XChart |
| `DinoApp.java`, `GameViewerController.java`, `GameViewer.fxml` | La ventana JavaFX |
| `Launcher.java` | Punto de entrada (Run) |
