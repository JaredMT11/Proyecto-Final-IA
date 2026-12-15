package dino;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class ProyectoTest {
    @Test
    void conPesosEnCeroLaSalidaEs05YSalta() {
        RedNeuronal red = new RedNeuronal(new double[21]);
        assertEquals(0.5, red.predecir(new double[]{0.3, 0.6, 0.5}), 1e-12);
        assertTrue(red.debeSaltar(new double[]{0.3, 0.6, 0.5}));
    }

    @Test
    void laRedRechazaUnVectorDeTamanoIncorrecto() {
        assertThrows(IllegalArgumentException.class, () -> new RedNeuronal(new double[20]));
    }

    @Test
    void elSesgoDeSalidaEstaEnLaPosicion20() {
        double[] theta = new double[21];
        theta[20] = -3;
        assertFalse(new RedNeuronal(theta).debeSaltar(new double[]{1, 1, 1}));
    }

    @Test
    void lasEntradasEstanNormalizadas() {
        for (double x : new Juego(1).entradas()) {
            assertTrue(x >= 0 && x <= 1);
        }
    }

    @Test
    void laAptitudEsDMas100PorO() {
        Juego j = Evaluacion.jugarPartida(Evaluacion.vectorAleatorio(new Random(7)), 101);
        assertEquals(j.distancia() + 100 * j.cactusSuperados, j.aptitud(), 1e-9);
    }

    @Test
    void laMismaSemillaDaLaMismaPartida() {
        double[] theta = Evaluacion.vectorAleatorio(new Random(3));
        assertEquals(Evaluacion.jugarPartida(theta, 5).aptitud(),
                Evaluacion.jugarPartida(theta, 5).aptitud());
    }

    @Test
    void gaUsa900EvaluacionesYNuncaEmpeora() {
        Resultado r = AlgoritmoGenetico.ejecutar(1);
        assertEquals(900, r.evaluaciones);
        for (int i = 1; i < r.mejorHistorico.length; i++) {
            assertTrue(r.mejorHistorico[i] >= r.mejorHistorico[i - 1]);
        }
    }

    @Test
    void psoUsa900EvaluacionesYMejoraALaRedInicial() {
        Resultado r = EnjambreParticulas.ejecutar(1);
        assertEquals(900, r.evaluaciones);
        assertTrue(r.mejorAptitud > r.mejorHistorico[0]);
        for (double v : r.mejorSolucion) {
            assertTrue(v >= -5 && v <= 5);
        }
    }
}
