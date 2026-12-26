package it.univ.smarttraffic.dominio.intervento;

import it.univ.smarttraffic.dominio.intervento.stato.RapportoFinale;
import it.univ.smarttraffic.dominio.traffico.Misurazione;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValoriInterventoTest {

    private static final Instant T0 = Instant.parse("2026-11-01T10:00:00Z");

    @Test
    void periodoRichiedeInizioStrettamentePrecedenteLaFine() {
        PeriodoPianificato p = new PeriodoPianificato(T0, T0.plusSeconds(3600));
        assertEquals(Duration.ofHours(1), p.durata());
        assertThrows(IllegalArgumentException.class, () -> new PeriodoPianificato(T0, T0));
        assertThrows(IllegalArgumentException.class, () -> new PeriodoPianificato(T0.plusSeconds(1), T0));
        assertThrows(NullPointerException.class, () -> new PeriodoPianificato(null, T0));
        assertThrows(NullPointerException.class, () -> new PeriodoPianificato(T0, null));
    }

    @Test
    void rapportoFinaleRichiedeAttivitaSvolteENormalizza() {
        RapportoFinale r = new RapportoFinale("  Buche riempite  ", "  Segnaletica da rifare ");
        assertEquals("Buche riempite", r.attivitaSvolte());
        assertEquals("Segnaletica da rifare", r.criticitaResidue());
        assertTrue(r.haCriticitaResidue());

        assertThrows(IllegalArgumentException.class, () -> new RapportoFinale("   ", ""));
        assertThrows(NullPointerException.class, () -> new RapportoFinale(null, ""));
    }

    @Test
    void criticitaResiduaNullEquivaleAAssenza() {
        RapportoFinale r = new RapportoFinale("Fatto", null);
        assertEquals("", r.criticitaResidue());
        assertFalse(r.haCriticitaResidue());
        assertEquals(new RapportoFinale("Fatto", ""), r);
    }

    @Test
    void misurazioneValidaLeGrandezzeFisiche() {
        new Misurazione(0.0, 0, T0);
        assertThrows(IllegalArgumentException.class, () -> new Misurazione(-0.1, 10, T0));
        assertThrows(IllegalArgumentException.class, () -> new Misurazione(Double.NaN, 10, T0));
        assertThrows(IllegalArgumentException.class, () -> new Misurazione(Double.POSITIVE_INFINITY, 10, T0));
        assertThrows(IllegalArgumentException.class, () -> new Misurazione(30, -1, T0));
        assertThrows(NullPointerException.class, () -> new Misurazione(30, 10, null));
    }
}
