package it.univ.smarttraffic.dominio.intervento.stato;

import java.util.OptionalLong;

public record InCorso(long idSquadra) implements StatoIntervento {

    @Override
    public String nome() {
        return "In corso";
    }

    @Override
    public OptionalLong squadraAssegnata() {
        return OptionalLong.of(idSquadra);
    }

    @Override
    public StatoIntervento completa(RapportoFinale rapporto) {
        return new Completato(idSquadra, rapporto);
    }
}
