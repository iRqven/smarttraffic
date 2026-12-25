package it.univ.smarttraffic.dominio.segnalazione;

import it.univ.smarttraffic.dominio.comune.Coordinate;
import it.univ.smarttraffic.dominio.comune.TransizioneNonConsentitaException;
import it.univ.smarttraffic.dominio.evento.EventoDominio;
import it.univ.smarttraffic.dominio.segnalazione.stato.InVerifica;
import it.univ.smarttraffic.dominio.segnalazione.stato.Inviata;
import it.univ.smarttraffic.dominio.segnalazione.stato.Respinta;
import it.univ.smarttraffic.dominio.segnalazione.stato.Risolta;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SegnalazioneTest {

    private static final Instant T0 = Instant.parse("2026-11-01T10:00:00Z");

    private static Segnalazione nuova() {
        return new Segnalazione(7, 1, 3, TipoSegnalazione.DISSESTO_STRADALE,
                new Coordinate(43.14, 13.07), "  Buca profonda ", T0);
    }


    @Test
    void nasceInStatoInviataSenzaEventiENormalizzaLaDescrizione() {
        Segnalazione s = nuova();
        assertInstanceOf(Inviata.class, s.getStato());
        assertEquals("Buca profonda", s.getDescrizione());
        assertTrue(s.getIdIntervento().isEmpty());
        assertTrue(s.prelevaEventi().isEmpty());
    }

    @Test
    void creazioneRifiutaDatiNonValidi() {
        Coordinate c = new Coordinate(1, 1);
        assertThrows(IllegalArgumentException.class,
                () -> new Segnalazione(1, 1, 1, TipoSegnalazione.ALTRO, c, "   ", T0));
        assertThrows(NullPointerException.class,
                () -> new Segnalazione(1, 1, 1, TipoSegnalazione.ALTRO, c, null, T0));
        assertThrows(NullPointerException.class,
                () -> new Segnalazione(1, 1, 1, null, c, "x", T0));
        assertThrows(NullPointerException.class,
                () -> new Segnalazione(1, 1, 1, TipoSegnalazione.ALTRO, null, "x", T0));
        assertThrows(NullPointerException.class,
                () -> new Segnalazione(1, 1, 1, TipoSegnalazione.ALTRO, c, "x", null));
    }


    @Test
    void ciclo_inviata_inVerifica_risolta() {
        Segnalazione s = nuova();
        s.prendiInCarico();
        assertInstanceOf(InVerifica.class, s.getStato());
        s.risolvi();
        assertInstanceOf(Risolta.class, s.getStato());
        assertTrue(s.getStato().isFinale());
    }

    @Test
    void ciclo_inviata_inVerifica_respinta_conservaLaMotivazione() {
        Segnalazione s = nuova();
        s.prendiInCarico();
        s.respingi("  Duplicato  ");
        assertEquals(new Respinta("Duplicato"), s.getStato());
        assertTrue(s.getStato().isFinale());
    }

    @Test
    void ogniTransizioneEmetteUnEventoConStatoPrecedenteENuovo() {
        Segnalazione s = nuova();
        s.prendiInCarico();
        s.risolvi();

        List<EventoDominio> eventi = s.prelevaEventi();
        assertEquals(2, eventi.size());
        SegnalazioneAggiornata primo = assertInstanceOf(SegnalazioneAggiornata.class, eventi.get(0));
        assertEquals(7, primo.idSegnalazione());
        assertEquals(1, primo.idAutore());
        assertInstanceOf(Inviata.class, primo.statoPrecedente());
        assertInstanceOf(InVerifica.class, primo.nuovoStato());
        SegnalazioneAggiornata secondo = assertInstanceOf(SegnalazioneAggiornata.class, eventi.get(1));
        assertInstanceOf(InVerifica.class, secondo.statoPrecedente());
        assertInstanceOf(Risolta.class, secondo.nuovoStato());
    }

    @Test
    void prelevaEventiSvuotaIlRegistro() {
        Segnalazione s = nuova();
        s.prendiInCarico();
        assertEquals(1, s.prelevaEventi().size());
        assertTrue(s.prelevaEventi().isEmpty());
    }


    @Test
    void daInviataSiPuoSoloPrendereInCarico() {
        Segnalazione s = nuova();
        assertThrows(TransizioneNonConsentitaException.class, s::risolvi);
        assertThrows(TransizioneNonConsentitaException.class, () -> s.respingi("no"));
        assertInstanceOf(Inviata.class, s.getStato());
        assertTrue(s.prelevaEventi().isEmpty());
    }

    @Test
    void daInVerificaNonSiPuoRiprendereInCarico() {
        Segnalazione s = nuova();
        s.prendiInCarico();
        s.prelevaEventi();
        assertThrows(TransizioneNonConsentitaException.class, s::prendiInCarico);
        assertInstanceOf(InVerifica.class, s.getStato());
        assertTrue(s.prelevaEventi().isEmpty());
    }

    @Test
    void gliStatiFinaliNonAmmettonoPiuNulla() {
        Segnalazione risolta = nuova();
        risolta.prendiInCarico();
        risolta.risolvi();
        assertThrows(TransizioneNonConsentitaException.class, risolta::prendiInCarico);
        assertThrows(TransizioneNonConsentitaException.class, risolta::risolvi);
        assertThrows(TransizioneNonConsentitaException.class, () -> risolta.respingi("x"));

        Segnalazione respinta = nuova();
        respinta.prendiInCarico();
        respinta.respingi("x");
        assertThrows(TransizioneNonConsentitaException.class, respinta::prendiInCarico);
        assertThrows(TransizioneNonConsentitaException.class, respinta::risolvi);
        assertThrows(TransizioneNonConsentitaException.class, () -> respinta.respingi("y"));
    }

    @Test
    void respingereConMotivazioneVuotaENonDannoseNonCambiaLoStato() {
        Segnalazione s = nuova();
        s.prendiInCarico();
        s.prelevaEventi();
        assertThrows(IllegalArgumentException.class, () -> s.respingi("   "));
        assertThrows(NullPointerException.class, () -> s.respingi(null));
        assertInstanceOf(InVerifica.class, s.getStato()); // atomicità: stato invariato
        assertTrue(s.prelevaEventi().isEmpty());
    }


    @Test
    void ilCollegamentoEAmmessoSoloInVerificaEUnaSolaVolta() {
        Segnalazione s = nuova();
        assertThrows(TransizioneNonConsentitaException.class, () -> s.collegaAIntervento(5));
        assertTrue(s.getIdIntervento().isEmpty());

        s.prendiInCarico();
        s.collegaAIntervento(5);
        assertEquals(5, s.getIdIntervento().getAsLong());
        assertThrows(TransizioneNonConsentitaException.class, () -> s.collegaAIntervento(6));
        assertEquals(5, s.getIdIntervento().getAsLong());
    }

    @Test
    void nonSiCollegaUnaSegnalazioneGiaChiusa() {
        Segnalazione s = nuova();
        s.prendiInCarico();
        s.risolvi();
        assertThrows(TransizioneNonConsentitaException.class, () -> s.collegaAIntervento(5));
    }

    @Test
    void ilCollegamentoNonEUnaTransizioneNonEmetteEventi() {
        Segnalazione s = nuova();
        s.prendiInCarico();
        s.prelevaEventi();
        s.collegaAIntervento(5);
        assertTrue(s.prelevaEventi().isEmpty());
    }


    @Test
    void ogniStatoDichiaraNomeEFinalita() {
        assertEquals("Inviata", new Inviata().nome());
        assertEquals("In verifica", new InVerifica().nome());
        assertEquals("Risolta", new Risolta().nome());
        assertEquals("Respinta", new Respinta("x").nome());
        assertFalse(new Inviata().isFinale());
        assertFalse(new InVerifica().isFinale());
        assertTrue(new InVerifica().consenteCollegamentoIntervento());
        assertFalse(new Inviata().consenteCollegamentoIntervento());
    }

    @Test
    void uguaglianzaDelleSegnalazioniPerIdentificatore() {
        Segnalazione a = nuova();
        Segnalazione b = new Segnalazione(7, 99, 99, TipoSegnalazione.ALTRO, new Coordinate(0, 0), "altro", T0);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
