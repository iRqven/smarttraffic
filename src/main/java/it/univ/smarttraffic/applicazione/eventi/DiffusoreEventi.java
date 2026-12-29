package it.univ.smarttraffic.applicazione.eventi;

import it.univ.smarttraffic.dominio.evento.ProduceEventi;
import it.univ.smarttraffic.dominio.evento.PublisherEventi;

import java.util.Collection;
import java.util.Objects;

// punto unico per diffondere gli eventi prodotti dagli aggregati
public final class DiffusoreEventi {

    private final PublisherEventi publisher;

    public DiffusoreEventi(PublisherEventi publisher) {
        this.publisher = Objects.requireNonNull(publisher, "Il publisher è obbligatorio");
    }

    public void diffondi(ProduceEventi... aggregati) {
        for (ProduceEventi aggregato : aggregati) {
            publisher.pubblicaTutti(aggregato.prelevaEventi());
        }
    }

    public void diffondi(Collection<? extends ProduceEventi> aggregati) {
        for (ProduceEventi aggregato : aggregati) {
            publisher.pubblicaTutti(aggregato.prelevaEventi());
        }
    }
}
