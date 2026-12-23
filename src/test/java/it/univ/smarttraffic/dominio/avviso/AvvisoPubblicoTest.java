package it.univ.smarttraffic.dominio.avviso;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AvvisoPubblicoTest {

    private static final Instant ORA = Instant.parse("2026-11-12T10:00:00Z");

    @Test
    void titoloEMessaggioVengonoRipuliti() {
        AvvisoPubblico a = new AvvisoPubblico(1, "  Lavori  ", " Via chiusa. ", ORA, GravitaAvviso.ATTENZIONE);
        assertEquals("Lavori", a.titolo());
        assertEquals("Via chiusa.", a.messaggio());
    }

    @Test
    void titoloEMessaggioHannoUnLimiteDiLunghezza() {
        assertThrows(IllegalArgumentException.class, () -> new AvvisoPubblico(
                1, "x".repeat(AvvisoPubblico.TITOLO_MASSIMO + 1), "m", ORA, GravitaAvviso.INFORMATIVO));
        assertThrows(IllegalArgumentException.class, () -> new AvvisoPubblico(
                1, "t", "x".repeat(AvvisoPubblico.MESSAGGIO_MASSIMO + 1), ORA, GravitaAvviso.INFORMATIVO));
        new AvvisoPubblico(1, "x".repeat(AvvisoPubblico.TITOLO_MASSIMO), "m", ORA, GravitaAvviso.INFORMATIVO);
    }

    @Test
    void vuotoONonPositivoRifiutato() {
        assertThrows(IllegalArgumentException.class, () -> new AvvisoPubblico(1, " ", "m", ORA, GravitaAvviso.CRITICO));
        assertThrows(IllegalArgumentException.class, () -> new AvvisoPubblico(1, "t", " ", ORA, GravitaAvviso.CRITICO));
        assertThrows(IllegalArgumentException.class, () -> new AvvisoPubblico(-1, "t", "m", ORA, GravitaAvviso.CRITICO));
    }

    @Test
    void dataEGravitaObbligatorie() {
        assertThrows(NullPointerException.class, () -> new AvvisoPubblico(1, "t", "m", null, GravitaAvviso.CRITICO));
        assertThrows(NullPointerException.class, () -> new AvvisoPubblico(1, "t", "m", ORA, null));
    }
}
