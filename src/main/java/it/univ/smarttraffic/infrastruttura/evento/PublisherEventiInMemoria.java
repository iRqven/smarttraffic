package it.univ.smarttraffic.infrastruttura.evento;

import it.univ.smarttraffic.dominio.evento.EventoDominio;
import it.univ.smarttraffic.dominio.evento.ListenerEventi;
import it.univ.smarttraffic.dominio.evento.PublisherEventi;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

// se un listener lancia un'eccezione gli altri vengono comunque eseguiti
public final class PublisherEventiInMemoria implements PublisherEventi {

    private static final System.Logger LOG =
            System.getLogger(PublisherEventiInMemoria.class.getName());

    private final List<Iscrizione<?>> iscrizioni = new CopyOnWriteArrayList<>();

    public <E extends EventoDominio> void iscrivi(Class<E> tipoEvento, ListenerEventi<? super E> listener) {
        iscrizioni.add(new Iscrizione<>(
                Objects.requireNonNull(tipoEvento, "Il tipo di evento è obbligatorio"),
                Objects.requireNonNull(listener, "Il listener è obbligatorio")));
    }

    @Override
    public void pubblica(EventoDominio evento) {
        Objects.requireNonNull(evento, "L'evento è obbligatorio");
        for (Iscrizione<?> iscrizione : iscrizioni) {
            if (!iscrizione.interessataA(evento)) {
                continue;
            }
            try {
                iscrizione.consegna(evento);
            } catch (RuntimeException e) {
                LOG.log(System.Logger.Level.WARNING,
                        "Un listener ha fallito nella gestione dell'evento " + evento, e);
            }
        }
    }

    private record Iscrizione<E extends EventoDominio>(Class<E> tipo, ListenerEventi<? super E> listener) {

        boolean interessataA(EventoDominio evento) {
            return tipo.isInstance(evento);
        }

        void consegna(EventoDominio evento) {
            listener.gestisci(tipo.cast(evento));
        }
    }
}
