package it.univ.smarttraffic.applicazione.sicurezza;

import it.univ.smarttraffic.dominio.comune.Email;
import it.univ.smarttraffic.dominio.utente.Ruolo;
import it.univ.smarttraffic.dominio.utente.Utente;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PoliticaAutorizzazioneTest {

    private static final PoliticaAutorizzazione POLITICA = PoliticaAutorizzazione.predefinita();

    private static final Map<Ruolo, Set<Azione>> ATTESO = Map.of(
            Ruolo.CITTADINO, EnumSet.of(
                    Azione.INVIARE_SEGNALAZIONE, Azione.CONSULTARE_PROPRIE_SEGNALAZIONI),
            Ruolo.OPERATORE_VIABILITA, EnumSet.of(
                    Azione.GESTIRE_SEGNALAZIONE, Azione.CHIUDERE_TRATTO, Azione.RIAPRIRE_TRATTO,
                    Azione.PROGRAMMARE_INTERVENTO, Azione.PUBBLICARE_AVVISO, Azione.CONFIGURARE_SOGLIE_TRAFFICO,
                    Azione.CONSULTARE_SEGNALAZIONI, Azione.CONSULTARE_INTERVENTI),
            Ruolo.RESPONSABILE_VIABILITA, EnumSet.of(
                    Azione.GESTIRE_SEGNALAZIONE, Azione.CHIUDERE_TRATTO, Azione.RIAPRIRE_TRATTO,
                    Azione.IMPORTARE_TRATTO, Azione.PROGRAMMARE_INTERVENTO, Azione.ASSEGNARE_SQUADRA, Azione.CONSULTARE_SQUADRE, Azione.PUBBLICARE_AVVISO, Azione.CONFIGURARE_SOGLIE_TRAFFICO, Azione.GESTIRE_UTENTI,
                    Azione.CONSULTARE_SEGNALAZIONI, Azione.CONSULTARE_INTERVENTI),
            Ruolo.SQUADRA_OPERATIVA, EnumSet.of(
                    Azione.AVVIARE_INTERVENTO, Azione.COMPLETARE_INTERVENTO,
                    Azione.CONSULTARE_PROPRI_INTERVENTI));

    private static Utente utente(Ruolo ruolo) {
        return new Utente(1, "Test", new Email("t@example.org"), ruolo);
    }

    @Test
    void laMatriceDeiPermessiEQuellaAttesaPerOgniCoppiaRuoloAzione() {
        for (Ruolo ruolo : Ruolo.values()) {
            for (Azione azione : Azione.values()) {
                assertEquals(ATTESO.get(ruolo).contains(azione), POLITICA.consente(ruolo, azione),
                        ruolo + " / " + azione);
            }
        }
    }

    @Test
    void soloIlCittadinoPuoInviareSegnalazioni() {
        for (Ruolo ruolo : Ruolo.values()) {
            assertEquals(ruolo == Ruolo.CITTADINO, POLITICA.consente(ruolo, Azione.INVIARE_SEGNALAZIONE), ruolo.name());
        }
    }

    @Test
    void L_operatoreEIlResponsabileApronoGliInterventi() {
        for (Ruolo ruolo : Ruolo.values()) {
            boolean atteso = ruolo == Ruolo.OPERATORE_VIABILITA || ruolo == Ruolo.RESPONSABILE_VIABILITA;
            assertEquals(atteso, POLITICA.consente(ruolo, Azione.PROGRAMMARE_INTERVENTO), ruolo.name());
        }
    }

    @Test
    void soloOperatoreEResponsabilePubblicanoAvvisi() {
        for (Ruolo ruolo : Ruolo.values()) {
            boolean atteso = ruolo == Ruolo.OPERATORE_VIABILITA || ruolo == Ruolo.RESPONSABILE_VIABILITA;
            assertEquals(atteso, POLITICA.consente(ruolo, Azione.PUBBLICARE_AVVISO), ruolo.name());
        }
    }

    @Test
    void soloIlResponsabileCoordinaAssegnandoLeSquadre() {
        for (Ruolo ruolo : Ruolo.values()) {
            boolean atteso = ruolo == Ruolo.RESPONSABILE_VIABILITA;
            assertEquals(atteso, POLITICA.consente(ruolo, Azione.ASSEGNARE_SQUADRA), ruolo.name());
            assertEquals(atteso, POLITICA.consente(ruolo, Azione.CONSULTARE_SQUADRE), ruolo.name());
        }
    }

    @Test
    void ilControlloAccessiNegaAlVisitatore() {
        ControlloAccessi accessi = new ControlloAccessi(POLITICA);
        for (Azione azione : Azione.values()) {
            assertFalse(accessi.consente(null, azione), azione.name());
            assertThrows(AccessoNegatoException.class, () -> accessi.verifica(null, azione));
        }
    }

    @Test
    void ilControlloAccessiUsaIlRuoloDellUtente() {
        ControlloAccessi accessi = new ControlloAccessi(POLITICA);
        accessi.verifica(utente(Ruolo.CITTADINO), Azione.INVIARE_SEGNALAZIONE);
        assertTrue(accessi.consente(utente(Ruolo.SQUADRA_OPERATIVA), Azione.AVVIARE_INTERVENTO));
        AccessoNegatoException e = assertThrows(AccessoNegatoException.class,
                () -> accessi.verifica(utente(Ruolo.CITTADINO), Azione.PROGRAMMARE_INTERVENTO));
        assertTrue(e.getMessage().contains("PROGRAMMARE_INTERVENTO"));
    }

    @Test
    void laPoliticaPersonalizzataFaUnaCopiaDifensiva() {
        Map<Ruolo, Set<Azione>> mappa = new EnumMap<>(Ruolo.class);
        Set<Azione> azioni = EnumSet.of(Azione.CHIUDERE_TRATTO);
        mappa.put(Ruolo.CITTADINO, azioni);
        PoliticaAutorizzazione p = new PoliticaAutorizzazione(mappa);

        azioni.add(Azione.PROGRAMMARE_INTERVENTO);
        mappa.clear();
        assertTrue(p.consente(Ruolo.CITTADINO, Azione.CHIUDERE_TRATTO));
        assertFalse(p.consente(Ruolo.CITTADINO, Azione.PROGRAMMARE_INTERVENTO));
        assertFalse(p.consente(Ruolo.OPERATORE_VIABILITA, Azione.CHIUDERE_TRATTO));
    }
}
