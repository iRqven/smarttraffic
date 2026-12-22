package it.univ.smarttraffic.dominio.mappa;

import it.univ.smarttraffic.dominio.comune.Coordinate;
import it.univ.smarttraffic.dominio.comune.IdOsm;

import java.util.Objects;

public record LuogoInteresse(long id, String nome, TipoLuogo tipo, Coordinate posizione, IdOsm riferimentoOsm) {

    private static final int NOME_MASSIMO = 255;

    public LuogoInteresse {
        if (id <= 0) {
            throw new IllegalArgumentException("L'identificativo del luogo deve essere positivo: " + id);
        }
        Objects.requireNonNull(nome, "Il nome è obbligatorio");
        nome = nome.strip();
        if (nome.isEmpty() || nome.length() > NOME_MASSIMO) {
            throw new IllegalArgumentException("Il nome deve avere da 1 a " + NOME_MASSIMO + " caratteri");
        }
        Objects.requireNonNull(tipo, "Il tipo di luogo è obbligatorio");
        Objects.requireNonNull(posizione, "La posizione è obbligatoria");
        Objects.requireNonNull(riferimentoOsm, "Il riferimento OSM è obbligatorio");
    }
}
