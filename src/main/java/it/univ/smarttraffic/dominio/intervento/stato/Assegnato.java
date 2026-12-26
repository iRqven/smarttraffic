package it.univ.smarttraffic.dominio.intervento.stato;

import java.util.OptionalLong;

public record Assegnato(long idSquadra) implements StatoIntervento {

    @Override
    public String nome() {
        return "Assegnato";
    }

    @Override
    public OptionalLong squadraAssegnata() {
        return OptionalLong.of(idSquadra);
    }

    @Override
    public StatoIntervento avvia() {
        return new InCorso(idSquadra);
    }
}
