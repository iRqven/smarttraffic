package it.univ.smarttraffic.infrastruttura.evento;

import it.univ.smarttraffic.applicazione.notifiche.NotificaSegnalazioneListener;
import it.univ.smarttraffic.dominio.evento.EventoDominio;
import it.univ.smarttraffic.dominio.segnalazione.SegnalazioneAggiornata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Objects;

// eventi pubblicati in transazione ma diffusi solo AFTER_COMMIT
@Component
public class PontiEventiSpring {

    private static final Logger LOG = LoggerFactory.getLogger(PontiEventiSpring.class);

    private final NotificaSegnalazioneListener notificaSegnalazione;

    public PontiEventiSpring(NotificaSegnalazioneListener notificaSegnalazione) {
        this.notificaSegnalazione = Objects.requireNonNull(notificaSegnalazione);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void registraNelLog(EventoDominio evento) {
        LOG.info("[evento] {}", evento);
    }

    // REQUIRES_NEW: al momento di AFTER_COMMIT la transazione originale è già conclusa
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public void notificaAutore(SegnalazioneAggiornata evento) {
        try {
            notificaSegnalazione.gestisci(evento);
        } catch (RuntimeException e) {
            LOG.warn("Notifica fallita per l'evento {}", evento, e);
        }
    }
}
