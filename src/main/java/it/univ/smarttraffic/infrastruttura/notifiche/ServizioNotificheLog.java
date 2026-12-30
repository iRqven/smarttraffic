package it.univ.smarttraffic.infrastruttura.notifiche;

import it.univ.smarttraffic.porte.servizi.Notifica;
import it.univ.smarttraffic.porte.servizi.ServizioNotifiche;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class ServizioNotificheLog implements ServizioNotifiche {

    private static final Logger LOG = LoggerFactory.getLogger(ServizioNotificheLog.class);

    @Override
    public void invia(Notifica notifica) {
        Objects.requireNonNull(notifica, "La notifica è obbligatoria");
        LOG.info("[NOTIFICA] a {} | oggetto: {} | testo: {}",
                notifica.destinatario(), notifica.oggetto(), notifica.testo());
    }
}
