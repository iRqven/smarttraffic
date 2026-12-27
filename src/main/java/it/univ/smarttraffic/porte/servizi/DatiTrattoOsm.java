package it.univ.smarttraffic.porte.servizi;

import it.univ.smarttraffic.dominio.comune.Geometria;

import java.util.Objects;

public record DatiTrattoOsm(String nome, Geometria geometria, int limiteVelocitaKmh) {

    public DatiTrattoOsm {
        Objects.requireNonNull(nome, "Il nome è obbligatorio");
        nome = nome.strip();
        if (nome.isEmpty()) {
            throw new IllegalArgumentException("Il nome del tratto non può essere vuoto");
        }
        Objects.requireNonNull(geometria, "La geometria è obbligatoria");
        if (limiteVelocitaKmh <= 0) {
            throw new IllegalArgumentException(
                    "Il limite di velocità deve essere positivo: " + limiteVelocitaKmh);
        }
    }
}
