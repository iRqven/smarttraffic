package it.univ.smarttraffic.dominio.evento;

import java.util.Collection;
import java.util.Objects;

public interface PublisherEventi {

    void pubblica(EventoDominio evento);

    default void pubblicaTutti(Collection<? extends EventoDominio> eventi) {
        Objects.requireNonNull(eventi, "L'elenco degli eventi è obbligatorio");
        for (EventoDominio evento : eventi) {
            pubblica(evento);
        }
    }
}
