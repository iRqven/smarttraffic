package it.univ.smarttraffic.dominio.rete;

import it.univ.smarttraffic.dominio.evento.EventoDominio;

import java.util.Objects;

public record StatoTrattoCambiato(long idTratto, StatoTratto statoPrecedente, StatoTratto nuovoStato)
        implements EventoDominio {

    public StatoTrattoCambiato {
        Objects.requireNonNull(statoPrecedente, "Lo stato precedente è obbligatorio");
        Objects.requireNonNull(nuovoStato, "Il nuovo stato è obbligatorio");
        if (statoPrecedente == nuovoStato) {
            throw new IllegalArgumentException(
                    "Un evento di cambiamento richiede due stati diversi: " + nuovoStato);
        }
    }
}
