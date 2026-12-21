package it.univ.smarttraffic.dominio.evento;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Non è thread-safe, come le entità che la contengono
public final class RegistroEventi {

    private final List<EventoDominio> pendenti = new ArrayList<>();

    public void registra(EventoDominio evento) {
        pendenti.add(Objects.requireNonNull(evento, "L'evento è obbligatorio"));
    }

    public List<EventoDominio> preleva() {
        List<EventoDominio> consegnati = List.copyOf(pendenti);
        pendenti.clear();
        return consegnati;
    }
}
