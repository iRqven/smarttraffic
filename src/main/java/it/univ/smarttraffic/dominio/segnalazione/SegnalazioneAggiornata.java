package it.univ.smarttraffic.dominio.segnalazione;

import it.univ.smarttraffic.dominio.evento.EventoDominio;
import it.univ.smarttraffic.dominio.segnalazione.stato.StatoSegnalazione;

import java.util.Objects;

public record SegnalazioneAggiornata(long idSegnalazione, long idAutore,
                                     StatoSegnalazione statoPrecedente, StatoSegnalazione nuovoStato)
        implements EventoDominio {

    public SegnalazioneAggiornata {
        Objects.requireNonNull(statoPrecedente, "Lo stato precedente è obbligatorio");
        Objects.requireNonNull(nuovoStato, "Il nuovo stato è obbligatorio");
    }
}
