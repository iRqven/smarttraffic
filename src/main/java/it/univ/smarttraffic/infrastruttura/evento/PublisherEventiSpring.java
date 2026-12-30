package it.univ.smarttraffic.infrastruttura.evento;

import it.univ.smarttraffic.dominio.evento.EventoDominio;
import it.univ.smarttraffic.dominio.evento.PublisherEventi;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class PublisherEventiSpring implements PublisherEventi {

    private final ApplicationEventPublisher publisher;

    public PublisherEventiSpring(ApplicationEventPublisher publisher) {
        this.publisher = Objects.requireNonNull(publisher, "Il publisher di Spring è obbligatorio");
    }

    @Override
    public void pubblica(EventoDominio evento) {
        publisher.publishEvent(Objects.requireNonNull(evento, "L'evento è obbligatorio"));
    }
}
