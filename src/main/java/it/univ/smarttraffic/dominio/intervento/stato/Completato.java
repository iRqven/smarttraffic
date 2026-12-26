package it.univ.smarttraffic.dominio.intervento.stato;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;

public record Completato(long idSquadra, RapportoFinale rapporto) implements StatoIntervento {

    public Completato {
        Objects.requireNonNull(rapporto, "Il rapporto finale è obbligatorio per completare un intervento");
    }

    @Override
    public String nome() {
        return "Completato";
    }

    @Override
    public boolean isFinale() {
        return true;
    }

    @Override
    public OptionalLong squadraAssegnata() {
        return OptionalLong.of(idSquadra);
    }

    @Override
    public Optional<RapportoFinale> rapportoFinale() {
        return Optional.of(rapporto);
    }
}
