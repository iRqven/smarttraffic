package it.univ.smarttraffic.dominio.intervento.stato;

import java.util.Objects;

public record RapportoFinale(String attivitaSvolte, String criticitaResidue) {

    public RapportoFinale {
        Objects.requireNonNull(attivitaSvolte, "La descrizione delle attività svolte è obbligatoria");
        attivitaSvolte = attivitaSvolte.strip();
        if (attivitaSvolte.isEmpty()) {
            throw new IllegalArgumentException("La descrizione delle attività svolte non può essere vuota");
        }
        criticitaResidue = criticitaResidue == null ? "" : criticitaResidue.strip();
    }

    public boolean haCriticitaResidue() {
        return !criticitaResidue.isEmpty();
    }
}
