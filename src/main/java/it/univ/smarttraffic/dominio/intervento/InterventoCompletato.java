package it.univ.smarttraffic.dominio.intervento;

import it.univ.smarttraffic.dominio.evento.EventoDominio;
import it.univ.smarttraffic.dominio.intervento.stato.RapportoFinale;

import java.util.Objects;
import java.util.Set;

public record InterventoCompletato(long idIntervento, long idTratto,
                                   Set<Long> idSegnalazioni, RapportoFinale rapporto)
        implements EventoDominio {

    public InterventoCompletato {
        Objects.requireNonNull(idSegnalazioni, "L'elenco delle segnalazioni è obbligatorio");
        idSegnalazioni = Set.copyOf(idSegnalazioni);
        Objects.requireNonNull(rapporto, "Il rapporto finale è obbligatorio");
    }
}
