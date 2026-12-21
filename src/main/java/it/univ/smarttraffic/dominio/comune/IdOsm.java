package it.univ.smarttraffic.dominio.comune;

import java.util.Locale;
import java.util.Objects;

public record IdOsm(TipoElementoOsm tipo, long valore) {

    public IdOsm {
        Objects.requireNonNull(tipo, "Il tipo di elemento OSM è obbligatorio");
        if (valore <= 0) {
            throw new IllegalArgumentException("L'id OSM deve essere positivo: " + valore);
        }
    }

    public static IdOsm way(long valore) {
        return new IdOsm(TipoElementoOsm.WAY, valore);
    }

    @Override
    public String toString() {
        return tipo.name().toLowerCase(Locale.ROOT) + "/" + valore;
    }
}
