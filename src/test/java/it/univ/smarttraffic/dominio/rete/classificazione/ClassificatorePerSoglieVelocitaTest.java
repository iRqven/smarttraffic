package it.univ.smarttraffic.dominio.rete.classificazione;

import it.univ.smarttraffic.dominio.rete.StatoTratto;
import it.univ.smarttraffic.dominio.traffico.Misurazione;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClassificatorePerSoglieVelocitaTest {

    private static final Instant T0 = Instant.parse("2026-11-01T10:00:00Z");
    private final ClassificatoreStatoTratto classificatore = new ClassificatorePerSoglieVelocita();

    private StatoTratto classifica(double velocita, int limite) {
        return classificatore.classifica(new Misurazione(velocita, 100, T0), limite);
    }

    @Test
    void classificaPerRapportoVelocitaLimite() {
        assertEquals(StatoTratto.REGOLARE, classifica(50, 50));
        assertEquals(StatoTratto.REGOLARE, classifica(60, 50));
        assertEquals(StatoTratto.RALLENTATO, classifica(30, 50));
        assertEquals(StatoTratto.CONGESTIONATO, classifica(12, 50));
        assertEquals(StatoTratto.CONGESTIONATO, classifica(0, 50));
    }

    @Test
    void leSoglieSonoInclusiveVersoLAlto() {
        assertEquals(StatoTratto.REGOLARE, classifica(35, 50));
        assertEquals(StatoTratto.RALLENTATO, classifica(34.99, 50));
        assertEquals(StatoTratto.RALLENTATO, classifica(20, 50));
        assertEquals(StatoTratto.CONGESTIONATO, classifica(19.99, 50));
    }

    @Test
    void ilRisultatoDipendeDalLimiteDelTratto() {
        assertEquals(StatoTratto.REGOLARE, classifica(30, 40));
        assertEquals(StatoTratto.RALLENTATO, classifica(30, 70));
        assertEquals(StatoTratto.CONGESTIONATO, classifica(30, 130));
    }

    @Test
    void nonProduceMaiLaChiusura() {
        for (double v = 0; v <= 200; v += 0.5) {
            assertEquals(true, classifica(v, 50).isDeterminabileDaSensori());
        }
    }

    @Test
    void sogliePersonalizzateSonoValidate() {
        ClassificatoreStatoTratto severo = new ClassificatorePerSoglieVelocita(0.9, 0.6);
        assertEquals(StatoTratto.RALLENTATO, severo.classifica(new Misurazione(40, 10, T0), 50));
        assertThrows(IllegalArgumentException.class, () -> new ClassificatorePerSoglieVelocita(0.4, 0.7));
        assertThrows(IllegalArgumentException.class, () -> new ClassificatorePerSoglieVelocita(0.5, 0.5));
        assertThrows(IllegalArgumentException.class, () -> new ClassificatorePerSoglieVelocita(1.1, 0.5));
        assertThrows(IllegalArgumentException.class, () -> new ClassificatorePerSoglieVelocita(0.7, 0.0));
    }

    @Test
    void rifiutaInputNonValidi() {
        assertThrows(NullPointerException.class, () -> classificatore.classifica(null, 50));
        assertThrows(IllegalArgumentException.class, () -> classifica(30, 0));
        assertThrows(IllegalArgumentException.class, () -> classifica(30, -50));
    }
}
