package it.univ.smarttraffic.dominio.traffico;

import java.time.Instant;
import java.util.Objects;

public record Misurazione(double velocitaMediaKmh, int flussoVeicoliOra, Instant rilevataIl) {

    public Misurazione {
        if (!Double.isFinite(velocitaMediaKmh) || velocitaMediaKmh < 0) {
            throw new IllegalArgumentException(
                    "La velocità media deve essere un numero finito non negativo: " + velocitaMediaKmh);
        }
        if (flussoVeicoliOra < 0) {
            throw new IllegalArgumentException(
                    "Il flusso veicolare non può essere negativo: " + flussoVeicoliOra);
        }
        Objects.requireNonNull(rilevataIl, "L'istante di rilevazione è obbligatorio");
    }
}
