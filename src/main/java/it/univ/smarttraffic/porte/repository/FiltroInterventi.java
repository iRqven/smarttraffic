package it.univ.smarttraffic.porte.repository;

import it.univ.smarttraffic.dominio.intervento.stato.StatoIntervento;

import java.util.Locale;
import java.util.Set;

// Un criterio null significa "nessun vincolo"
public record FiltroInterventi(Stato stato, Long idTratto, Set<Long> idSquadre) {

    public FiltroInterventi {
        idSquadre = idSquadre == null ? null : Set.copyOf(idSquadre);
    }

    // Codici stabili degli stati: vedi FiltroSegnalazioni.Stato
    public enum Stato {
        PROGRAMMATO, ASSEGNATO, IN_CORSO, COMPLETATO;

        public static Stato di(StatoIntervento stato) {
            return valueOf(stato.nome().toUpperCase(Locale.ROOT).replace(' ', '_'));
        }

        public boolean corrisponde(StatoIntervento stato) {
            return this == di(stato);
        }
    }

    public static FiltroInterventi nessuno() {
        return new FiltroInterventi(null, null, null);
    }

    public FiltroInterventi soloSquadre(Set<Long> squadreAmmesse) {
        return new FiltroInterventi(stato, idTratto, squadreAmmesse);
    }
}
