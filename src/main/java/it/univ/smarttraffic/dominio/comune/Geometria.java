package it.univ.smarttraffic.dominio.comune;

import java.util.List;
import java.util.Objects;

public record Geometria(List<Coordinate> punti) {

    private static final int PUNTI_MINIMI = 2;

    public Geometria {
        Objects.requireNonNull(punti, "L'elenco dei punti è obbligatorio");
        punti = List.copyOf(punti);
        if (punti.size() < PUNTI_MINIMI) {
            throw new IllegalArgumentException(
                    "Una geometria richiede almeno " + PUNTI_MINIMI + " punti, ricevuti: " + punti.size());
        }
    }

    public Coordinate inizio() {
        return punti.get(0);
    }

    public Coordinate fine() {
        return punti.get(punti.size() - 1);
    }

    public double lunghezzaMetri() {
        double totale = 0.0;
        for (int i = 1; i < punti.size(); i++) {
            totale += punti.get(i - 1).distanzaMetri(punti.get(i));
        }
        return totale;
    }
}
