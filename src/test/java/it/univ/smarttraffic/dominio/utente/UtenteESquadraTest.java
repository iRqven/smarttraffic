package it.univ.smarttraffic.dominio.utente;

import it.univ.smarttraffic.dominio.comune.Email;
import it.univ.smarttraffic.dominio.comune.TransizioneNonConsentitaException;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UtenteESquadraTest {

    private static final Email EMAIL = new Email("elena.neri@example.org");


    @Test
    void utenteNormalizzaIlNomeEValidaIDati() {
        Utente u = new Utente(3, "  Elena Neri ", EMAIL, Ruolo.RESPONSABILE_VIABILITA);
        assertEquals("Elena Neri", u.getNome());
        assertThrows(IllegalArgumentException.class, () -> new Utente(1, " ", EMAIL, Ruolo.CITTADINO));
        assertThrows(NullPointerException.class, () -> new Utente(1, null, EMAIL, Ruolo.CITTADINO));
        assertThrows(NullPointerException.class, () -> new Utente(1, "x", null, Ruolo.CITTADINO));
        assertThrows(NullPointerException.class, () -> new Utente(1, "x", EMAIL, null));
    }

    @Test
    void cambiareRuoloCreaUnNuovoOggettoSenzaModificareLOriginale() {
        Utente cittadino = new Utente(3, "Elena", EMAIL, Ruolo.CITTADINO);
        Utente operatore = cittadino.conRuolo(Ruolo.OPERATORE_VIABILITA);
        assertNotSame(cittadino, operatore);
        assertEquals(Ruolo.CITTADINO, cittadino.getRuolo());
        assertEquals(Ruolo.OPERATORE_VIABILITA, operatore.getRuolo());
        assertEquals(cittadino, operatore);
    }


    private static SquadraOperativa nuova() {
        return new SquadraOperativa(100, "  Squadra Nord ");
    }

    @Test
    void laSquadraNasceDisponibile() {
        SquadraOperativa s = nuova();
        assertEquals("Squadra Nord", s.getNome());
        assertEquals(DisponibilitaSquadra.DISPONIBILE, s.getDisponibilita());
        assertTrue(s.isDisponibile());
        assertTrue(s.getIdMembri().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> new SquadraOperativa(1, " "));
        assertThrows(NullPointerException.class, () -> new SquadraOperativa(1, null));
    }

    @Test
    void impegnaELiberaSeguonoLaDisponibilita() {
        SquadraOperativa s = nuova();
        s.impegna();
        assertEquals(DisponibilitaSquadra.IMPEGNATA, s.getDisponibilita());
        assertFalse(s.isDisponibile());
        assertThrows(TransizioneNonConsentitaException.class, s::impegna);
        s.libera();
        assertTrue(s.isDisponibile());
        assertThrows(TransizioneNonConsentitaException.class, s::libera);
    }

    @Test
    void sospendiERiattivaSeguonoLaDisponibilita() {
        SquadraOperativa s = nuova();
        s.sospendi();
        assertEquals(DisponibilitaSquadra.NON_DISPONIBILE, s.getDisponibilita());
        assertThrows(TransizioneNonConsentitaException.class, s::impegna);
        assertThrows(TransizioneNonConsentitaException.class, s::sospendi);
        assertThrows(TransizioneNonConsentitaException.class, s::libera);
        s.riattiva();
        assertTrue(s.isDisponibile());
        assertThrows(TransizioneNonConsentitaException.class, s::riattiva);
    }

    @Test
    void unaSquadraImpegnataNonPuoEssereSospesa() {
        SquadraOperativa s = nuova();
        s.impegna();
        assertThrows(TransizioneNonConsentitaException.class, s::sospendi);
        assertEquals(DisponibilitaSquadra.IMPEGNATA, s.getDisponibilita());
    }

    @Test
    void imembriSonoUnInsiemeConCopiaDifensiva() {
        SquadraOperativa s = nuova();
        assertTrue(s.aggiungiMembro(4));
        assertFalse(s.aggiungiMembro(4));
        assertTrue(s.aggiungiMembro(5));
        assertEquals(Set.of(4L, 5L), s.getIdMembri());
        assertThrows(UnsupportedOperationException.class, () -> s.getIdMembri().add(6L));
        assertTrue(s.rimuoviMembro(4));
        assertFalse(s.rimuoviMembro(4));
        assertEquals(Set.of(5L), s.getIdMembri());
    }
}
