package it.univ.smarttraffic.applicazione.avvisi;

import it.univ.smarttraffic.applicazione.sicurezza.Azione;
import it.univ.smarttraffic.applicazione.sicurezza.ControlloAccessi;
import it.univ.smarttraffic.dominio.avviso.AvvisoPubblico;
import it.univ.smarttraffic.dominio.avviso.GravitaAvviso;
import it.univ.smarttraffic.dominio.utente.Utente;
import it.univ.smarttraffic.porte.repository.AvvisoPubblicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

@Service
@Transactional
public class InserimentoAvvisoService {

    private final AvvisoPubblicoRepository avvisi;
    private final ControlloAccessi accessi;
    private final Clock orologio;

    public InserimentoAvvisoService(AvvisoPubblicoRepository avvisi, ControlloAccessi accessi, Clock orologio) {
        this.avvisi = Objects.requireNonNull(avvisi);
        this.accessi = Objects.requireNonNull(accessi);
        this.orologio = Objects.requireNonNull(orologio);
    }

    public AvvisoPubblico pubblica(Utente attore, String titolo, String messaggio, GravitaAvviso gravita) {
        accessi.verifica(attore, Azione.PUBBLICARE_AVVISO);
        AvvisoPubblico avviso = new AvvisoPubblico(avvisi.prossimoId(), titolo, messaggio,
                Instant.now(orologio), gravita);
        avvisi.salva(avviso);
        return avviso;
    }
}
