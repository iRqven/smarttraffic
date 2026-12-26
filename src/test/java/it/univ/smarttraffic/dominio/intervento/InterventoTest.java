package it.univ.smarttraffic.dominio.intervento;

import it.univ.smarttraffic.dominio.comune.TransizioneNonConsentitaException;
import it.univ.smarttraffic.dominio.evento.EventoDominio;
import it.univ.smarttraffic.dominio.intervento.stato.Assegnato;
import it.univ.smarttraffic.dominio.intervento.stato.Completato;
import it.univ.smarttraffic.dominio.intervento.stato.InCorso;
import it.univ.smarttraffic.dominio.intervento.stato.Programmato;
import it.univ.smarttraffic.dominio.intervento.stato.RapportoFinale;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InterventoTest {

    private static final Instant T0 = Instant.parse("2026-11-01T10:00:00Z");
    private static final PeriodoPianificato PERIODO = new PeriodoPianificato(T0, T0.plusSeconds(3600));
    private static final RapportoFinale RAPPORTO = new RapportoFinale("Buche riempite", "");

    private static Intervento nuovo() {
        return new Intervento(9, 2, PrioritaIntervento.URGENTE, PERIODO, Set.of(7L, 8L));
    }

    private static Intervento inCorso() {
        Intervento i = nuovo();
        i.assegna(100);
        i.avvia();
        i.prelevaEventi();
        return i;
    }


    @Test
    void nasceProgrammatoSenzaSquadraNeRapportoNeEventi() {
        Intervento i = nuovo();
        assertInstanceOf(Programmato.class, i.getStato());
        assertTrue(i.getIdSquadra().isEmpty());
        assertTrue(i.getRapportoFinale().isEmpty());
        assertEquals(Set.of(7L, 8L), i.getIdSegnalazioni());
        assertTrue(i.prelevaEventi().isEmpty());
    }

    @Test
    void ilCostruttoreSenzaSegnalazioniCreaUnInterventoVuoto() {
        Intervento i = new Intervento(1, 2, PrioritaIntervento.BASSA, PERIODO);
        assertTrue(i.getIdSegnalazioni().isEmpty());
    }

    @Test
    void creazioneRifiutaDatiNonValidi() {
        assertThrows(NullPointerException.class, () -> new Intervento(1, 2, null, PERIODO, Set.of()));
        assertThrows(NullPointerException.class, () -> new Intervento(1, 2, PrioritaIntervento.ALTA, null, Set.of()));
        assertThrows(NullPointerException.class, () -> new Intervento(1, 2, PrioritaIntervento.ALTA, PERIODO, null));
        Set<Long> conNull = new HashSet<>();
        conNull.add(null);
        assertThrows(NullPointerException.class,
                () -> new Intervento(1, 2, PrioritaIntervento.ALTA, PERIODO, conNull));
    }

    @Test
    void leSegnalazioniSonoUnaCopiaDifensivaImmutabile() {
        Set<Long> originale = new HashSet<>(Set.of(1L));
        Intervento i = new Intervento(1, 2, PrioritaIntervento.ALTA, PERIODO, originale);
        originale.add(2L);
        assertEquals(Set.of(1L), i.getIdSegnalazioni());
        assertThrows(UnsupportedOperationException.class, () -> i.getIdSegnalazioni().add(3L));
    }


    @Test
    void cicloCompleto() {
        Intervento i = nuovo();
        i.assegna(100);
        Assegnato a = assertInstanceOf(Assegnato.class, i.getStato());
        assertEquals(100, a.idSquadra());
        assertEquals(100, i.getIdSquadra().getAsLong());

        i.avvia();
        assertInstanceOf(InCorso.class, i.getStato());
        assertEquals(100, i.getIdSquadra().getAsLong());

        i.completa(RAPPORTO);
        Completato c = assertInstanceOf(Completato.class, i.getStato());
        assertEquals(RAPPORTO, c.rapporto());
        assertEquals(RAPPORTO, i.getRapportoFinale().orElseThrow());
        assertEquals(100, i.getIdSquadra().getAsLong());
        assertTrue(i.getStato().isFinale());
    }

    @Test
    void assegnareEdCompletareEmetteGliEventiPrevisti() {
        Intervento i = nuovo();
        i.assegna(100);
        i.avvia();
        i.completa(RAPPORTO);

        List<EventoDominio> eventi = i.prelevaEventi();
        assertEquals(2, eventi.size());
        InterventoAssegnato assegnato = assertInstanceOf(InterventoAssegnato.class, eventi.get(0));
        assertEquals(9, assegnato.idIntervento());
        assertEquals(2, assegnato.idTratto());
        assertEquals(100, assegnato.idSquadra());
        InterventoCompletato completato = assertInstanceOf(InterventoCompletato.class, eventi.get(1));
        assertEquals(9, completato.idIntervento());
        assertEquals(Set.of(7L, 8L), completato.idSegnalazioni()); // serve a chi deve risolverle
        assertEquals(RAPPORTO, completato.rapporto());
    }


    @Test
    void daProgrammatoSiPuoSoloAssegnare() {
        Intervento i = nuovo();
        assertThrows(TransizioneNonConsentitaException.class, i::avvia);
        assertThrows(TransizioneNonConsentitaException.class, () -> i.completa(RAPPORTO));
        assertInstanceOf(Programmato.class, i.getStato());
        assertTrue(i.prelevaEventi().isEmpty());
    }

    @Test
    void daAssegnatoSiPuoSoloAvviare() {
        Intervento i = nuovo();
        i.assegna(100);
        i.prelevaEventi();
        assertThrows(TransizioneNonConsentitaException.class, () -> i.assegna(101));
        assertThrows(TransizioneNonConsentitaException.class, () -> i.completa(RAPPORTO));
        assertEquals(100, i.getIdSquadra().getAsLong());
        assertTrue(i.prelevaEventi().isEmpty());
    }

    @Test
    void daInCorsoSiPuoSoloCompletare() {
        Intervento i = inCorso();
        assertThrows(TransizioneNonConsentitaException.class, () -> i.assegna(101));
        assertThrows(TransizioneNonConsentitaException.class, i::avvia);
        assertInstanceOf(InCorso.class, i.getStato());
    }

    @Test
    void completareSenzaRapportoENonPossibileENonCambiaLoStato() {
        Intervento i = inCorso();
        assertThrows(NullPointerException.class, () -> i.completa(null));
        assertInstanceOf(InCorso.class, i.getStato());
        assertTrue(i.prelevaEventi().isEmpty());
    }

    @Test
    void unInterventoCompletatoENonModificabile() {
        Intervento i = inCorso();
        i.completa(RAPPORTO);
        i.prelevaEventi();
        assertThrows(TransizioneNonConsentitaException.class, () -> i.assegna(1));
        assertThrows(TransizioneNonConsentitaException.class, i::avvia);
        assertThrows(TransizioneNonConsentitaException.class, () -> i.completa(RAPPORTO));
        assertTrue(i.prelevaEventi().isEmpty());
    }


    @Test
    void siPossonoCollegareSegnalazioniFinoAlCompletamento() {
        Intervento i = nuovo();
        i.collegaSegnalazione(10);
        assertEquals(Set.of(7L, 8L, 10L), i.getIdSegnalazioni());
        i.assegna(100);
        i.collegaSegnalazione(11);
        i.avvia();
        i.collegaSegnalazione(12);
        assertEquals(Set.of(7L, 8L, 10L, 11L, 12L), i.getIdSegnalazioni());
    }

    @Test
    void collegareDueVolteLaStessaSegnalazioneEVietato() {
        Intervento i = nuovo();
        assertThrows(TransizioneNonConsentitaException.class, () -> i.collegaSegnalazione(7));
    }

    @Test
    void dopoIlCompletamentoNonSiCollegaPiuNulla() {
        Intervento i = inCorso();
        i.completa(RAPPORTO);
        assertThrows(TransizioneNonConsentitaException.class, () -> i.collegaSegnalazione(99));
        assertEquals(Set.of(7L, 8L), i.getIdSegnalazioni());
    }


    @Test
    void ogniStatoDichiaraIlProprioNome() {
        assertEquals("Programmato", new Programmato().nome());
        assertEquals("Assegnato", new Assegnato(1).nome());
        assertEquals("In corso", new InCorso(1).nome());
        assertEquals("Completato", new Completato(1, RAPPORTO).nome());
    }

    @Test
    void completatoRichiedeIlRapporto() {
        assertThrows(NullPointerException.class, () -> new Completato(1, null));
    }

    @Test
    void uguaglianzaPerIdentificatore() {
        Intervento a = nuovo();
        Intervento b = new Intervento(9, 99, PrioritaIntervento.BASSA, PERIODO);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void ilMotivoSiConservaPulito() {
        Intervento i = new Intervento(1, 2, PrioritaIntervento.ALTA, PERIODO, "  Lavori di asfaltatura  ", Set.of());
        assertEquals("Lavori di asfaltatura", i.getMotivo());
    }

    @Test
    void ilMotivoEObbligatorioNonVuotoENonTroppoLungo() {
        assertThrows(NullPointerException.class,
                () -> new Intervento(1, 2, PrioritaIntervento.ALTA, PERIODO, null, Set.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new Intervento(1, 2, PrioritaIntervento.ALTA, PERIODO, "   ", Set.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new Intervento(1, 2, PrioritaIntervento.ALTA, PERIODO, "x".repeat(501), Set.of()));
        assertEquals(500, new Intervento(1, 2, PrioritaIntervento.ALTA, PERIODO, "x".repeat(500), Set.of())
                .getMotivo().length());
    }

    @Test
    void senzaMotivoEsplicitoSiUsaQuelloNonIndicato() {
        assertEquals(Intervento.MOTIVO_NON_INDICATO, nuovo().getMotivo());
    }
}
