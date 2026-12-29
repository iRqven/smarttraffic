package it.univ.smarttraffic.applicazione.sicurezza;

import it.univ.smarttraffic.dominio.utente.Ruolo;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class PoliticaAutorizzazione {

    private final Map<Ruolo, Set<Azione>> permessi;

    public PoliticaAutorizzazione(Map<Ruolo, Set<Azione>> permessi) {
        Objects.requireNonNull(permessi, "La mappa dei permessi è obbligatoria");
        Map<Ruolo, Set<Azione>> copia = new EnumMap<>(Ruolo.class);
        permessi.forEach((ruolo, azioni) -> copia.put(
                Objects.requireNonNull(ruolo, "Ruolo null nella mappa dei permessi"),
                Set.copyOf(azioni)));
        this.permessi = copia;
    }

    public static PoliticaAutorizzazione predefinita() {
        Map<Ruolo, Set<Azione>> m = new EnumMap<>(Ruolo.class);
        m.put(Ruolo.CITTADINO, EnumSet.of(
                Azione.INVIARE_SEGNALAZIONE,
                Azione.CONSULTARE_PROPRIE_SEGNALAZIONI));
        m.put(Ruolo.OPERATORE_VIABILITA, EnumSet.of(
                Azione.GESTIRE_SEGNALAZIONE,
                Azione.CONSULTARE_SEGNALAZIONI,
                Azione.CONSULTARE_INTERVENTI,
                Azione.PROGRAMMARE_INTERVENTO,
                Azione.CHIUDERE_TRATTO,
                Azione.RIAPRIRE_TRATTO,
                Azione.CONFIGURARE_SOGLIE_TRAFFICO,
                Azione.PUBBLICARE_AVVISO));
        m.put(Ruolo.RESPONSABILE_VIABILITA, EnumSet.of(
                Azione.GESTIRE_SEGNALAZIONE,
                Azione.CONSULTARE_SEGNALAZIONI,
                Azione.CONSULTARE_INTERVENTI,
                Azione.CHIUDERE_TRATTO,
                Azione.RIAPRIRE_TRATTO,
                Azione.IMPORTARE_TRATTO,
                Azione.CONFIGURARE_SOGLIE_TRAFFICO,
                Azione.PROGRAMMARE_INTERVENTO,
                Azione.ASSEGNARE_SQUADRA,
                Azione.CONSULTARE_SQUADRE,
                Azione.PUBBLICARE_AVVISO,
                Azione.GESTIRE_UTENTI));
        m.put(Ruolo.SQUADRA_OPERATIVA, EnumSet.of(
                Azione.AVVIARE_INTERVENTO,
                Azione.COMPLETARE_INTERVENTO,
                Azione.CONSULTARE_PROPRI_INTERVENTI));
        return new PoliticaAutorizzazione(m);
    }

    public boolean consente(Ruolo ruolo, Azione azione) {
        Objects.requireNonNull(ruolo, "Il ruolo è obbligatorio");
        Objects.requireNonNull(azione, "L'azione è obbligatoria");
        return permessi.getOrDefault(ruolo, Set.of()).contains(azione);
    }
}
