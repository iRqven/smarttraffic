package it.univ.smarttraffic.dominio.rete.classificazione;

import it.univ.smarttraffic.dominio.rete.StatoTratto;
import it.univ.smarttraffic.dominio.traffico.Misurazione;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClassificatoreConfigurabileTest {

    private static Misurazione velocita(double kmh) {
        return new Misurazione(kmh, 900, Instant.parse("2026-11-13T10:00:00Z"));
    }

    @Test
    void conLeSoglieInizialiClassificaComeIlClassificatoreSemplice() {
        var c = new ClassificatoreConfigurabile(SoglieTraffico.predefinite());
        assertEquals(StatoTratto.REGOLARE, c.classifica(velocita(40), 50));
        assertEquals(StatoTratto.RALLENTATO, c.classifica(velocita(25), 50));
        assertEquals(StatoTratto.CONGESTIONATO, c.classifica(velocita(10), 50));
    }

    @Test
    void cambiandoLeSoglieCambiaSubitoLaClassificazione() {
        var c = new ClassificatoreConfigurabile(SoglieTraffico.predefinite());
        assertEquals(StatoTratto.RALLENTATO, c.classifica(velocita(25), 50));
        c.impostaSoglie(new SoglieTraffico(0.50, 0.20));
        assertEquals(StatoTratto.REGOLARE, c.classifica(velocita(25), 50));
        assertEquals(new SoglieTraffico(0.50, 0.20), c.soglie());
    }

    @Test
    void leSoglieIncoerentiSonoRifiutateEIlVecchioValoreRestaInVigore() {
        assertThrows(IllegalArgumentException.class, () -> new SoglieTraffico(0.3, 0.5));
        assertThrows(IllegalArgumentException.class, () -> new SoglieTraffico(1.2, 0.5));
        assertThrows(IllegalArgumentException.class, () -> new SoglieTraffico(0.7, 0));
        assertThrows(IllegalArgumentException.class, () -> new SoglieTraffico(Double.NaN, 0.4));
        var c = new ClassificatoreConfigurabile(SoglieTraffico.predefinite());
        assertEquals(SoglieTraffico.predefinite(), c.soglie());
    }
}
