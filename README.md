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

## Guía para explicar el proyecto

Estos son los puntos que el profesor puede preguntar y dónde está cada uno.

**1. Propagación hacia adelante** → `RedNeuronal.predecir()`
Cada neurona oculta j suma su sesgo más entrada × peso de las 3 entradas y aplica `tanh`. La salida suma su sesgo más h × peso de las 4 ocultas y aplica la sigmoide. Si la salida es ≥ 0.5, salta.

**2. Representación de pesos y sesgos** → comentario al inicio de `RedNeuronal.java`
Una solución es un arreglo de 21 números. Del 0 al 11 son los pesos entrada→oculta (`theta[i*4 + j]`), del 12 al 15 los pesos oculta→salida, del 16 al 19 los sesgos ocultos y el 20 es el sesgo de salida. En el GA ese arreglo es el cromosoma; en el PSO es la posición de la partícula.

**3. Función objetivo** → `Juego.aptitud()` y `Evaluacion.aptitud()`
f = D + 100·O (D = distancia, O = cactus superados). Cada solución juega 3 partidas (semillas 1, 2 y 3) y su aptitud es el promedio, para que no gane una red solo por suerte. Cada partida termina al chocar o a los 5000 pasos.

**4. Entradas de la red** → `Juego.entradas()`
Distancia al cactus ÷ 300 (máximo 1), altura del cactus ÷ 50 y velocidad ÷ 14. Todas quedan entre 0 y 1.

**5. Algoritmo genético** → `AlgoritmoGenetico.ejecutar()`
Evaluar a los 30 → el mejor pasa directo (elitismo) → elegir padres por torneo de 3 → cruce aritmético con probabilidad 0.8 → mutación de cada gen con probabilidad 0.1 (se le suma un número aleatorio normal con σ = 0.5) → repetir 30 generaciones.

**6. PSO** → `EnjambreParticulas.ejecutar()`
Evaluar cada partícula y actualizar su pBest y el gBest → nueva velocidad `v = 0.7v + 1.5·r1·(pBest − x) + 1.5·r2·(gBest − x)` → nueva posición `x = x + v` → repetir 30 iteraciones.

**7. Integración juego + red + metaheurística** → `Evaluacion.jugarPartida()`
Crear la red con θ → reiniciar el juego → en cada paso: entradas → la red decide → el juego avanza → al terminar, regresar la aptitud. El GA y el PSO solo llaman a `Evaluacion.aptitud(θ)`.

**8. Antes vs. después** → `Experimentos.antesVsDespues()`
La red aleatoria y las redes entrenadas juegan las partidas 101 a 105, que nunca se usaron para entrenar.

## Archivos que se generan en `resultados/`

| Archivo | Contenido |
|---|---|
| `red_inicial.txt` | Red aleatoria usada como "antes" |
| `mejor_red_ga.txt`, `mejor_red_pso.txt` | Los 21 parámetros de la mejor red de cada algoritmo |
| `aptitud_ga.csv`, `aptitud_pso.csv` | Mejor, promedio y mejor histórico por generación/iteración |
| `grafica_aptitud_ga.png`, `grafica_aptitud_pso.png` | Gráficas de aptitud |
| `antes_vs_despues.csv` | Las 3 redes en las partidas 101 a 105 |
| `comparacion_corridas.csv`, `comparacion_resumen.csv` | Las 10 corridas y sus estadísticas |
| `grafica_convergencia_ga_vs_pso.png` | Convergencia promedio de GA vs. PSO |

Los resultados son reproducibles: todo usa semillas fijas, así que en cualquier computadora salen los mismos números (solo cambian los tiempos).
