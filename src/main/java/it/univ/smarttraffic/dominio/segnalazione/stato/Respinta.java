package it.univ.smarttraffic.dominio.segnalazione.stato;

import java.util.Objects;

public record Respinta(String motivazione) implements StatoSegnalazione {

    public Respinta {
        Objects.requireNonNull(motivazione, "La motivazione del rifiuto è obbligatoria");
        motivazione = motivazione.strip();
        if (motivazione.isEmpty()) {
            throw new IllegalArgumentException("La motivazione del rifiuto non può essere vuota");
        }
    }

    @Override
    public String nome() {
        return "Respinta";
    }

    @Override
    public boolean isFinale() {
        return true;
    }
}
