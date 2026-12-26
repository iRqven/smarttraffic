package it.univ.smarttraffic.dominio.intervento;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public record PeriodoPianificato(Instant inizio, Instant fine) {

    public PeriodoPianificato {
        Objects.requireNonNull(inizio, "L'inizio è obbligatorio");
        Objects.requireNonNull(fine, "La fine è obbligatoria");
        if (!inizio.isBefore(fine)) {
            throw new IllegalArgumentException(
                    "L'inizio deve precedere la fine: " + inizio + " - " + fine);
        }
    }

    public Duration durata() {
        return Duration.between(inizio, fine);
    }
}
