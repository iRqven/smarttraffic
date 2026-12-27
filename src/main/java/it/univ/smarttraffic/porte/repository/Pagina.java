package it.univ.smarttraffic.porte.repository;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public record Pagina<T>(List<T> elementi, int pagina, int dimensione, long totaleElementi) {

    public Pagina {
        elementi = List.copyOf(Objects.requireNonNull(elementi, "Gli elementi sono obbligatori"));
        if (totaleElementi < elementi.size()) {
            throw new IllegalArgumentException("Il totale non può essere inferiore agli elementi della pagina");
        }
    }

    public static <T> Pagina<T> vuota(RichiestaPagina richiesta) {
        return new Pagina<>(List.of(), richiesta.pagina(), richiesta.dimensione(), 0);
    }

    public static <T> Pagina<T> estraiDa(List<T> elencoCompleto, RichiestaPagina richiesta) {
        long da = Math.min(richiesta.scostamento(), elencoCompleto.size());
        long a = Math.min(da + richiesta.dimensione(), elencoCompleto.size());
        return new Pagina<>(elencoCompleto.subList((int) da, (int) a),
                richiesta.pagina(), richiesta.dimensione(), elencoCompleto.size());
    }

    public int totalePagine() {
        return (int) ((totaleElementi + dimensione - 1) / dimensione);
    }

    public <R> Pagina<R> mappa(Function<? super T, ? extends R> funzione) {
        return new Pagina<>(elementi.stream().<R>map(funzione).toList(), pagina, dimensione, totaleElementi);
    }
}
