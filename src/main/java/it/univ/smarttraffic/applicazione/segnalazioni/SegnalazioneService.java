package it.univ.smarttraffic.applicazione.segnalazioni;

import it.univ.smarttraffic.applicazione.comune.EntitaNonTrovataException;
import it.univ.smarttraffic.applicazione.eventi.DiffusoreEventi;
import it.univ.smarttraffic.applicazione.sicurezza.Azione;
import it.univ.smarttraffic.applicazione.sicurezza.ControlloAccessi;
import it.univ.smarttraffic.dominio.comune.Coordinate;
import it.univ.smarttraffic.dominio.segnalazione.Segnalazione;
import it.univ.smarttraffic.dominio.segnalazione.TipoSegnalazione;
import it.univ.smarttraffic.dominio.utente.Utente;
import it.univ.smarttraffic.porte.repository.SegnalazioneRepository;
import it.univ.smarttraffic.porte.repository.TrattoStradaleRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.function.Consumer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SegnalazioneService {

    private final SegnalazioneRepository segnalazioni;
    private final TrattoStradaleRepository tratti;
    private final ControlloAccessi accessi;
    private final DiffusoreEventi eventi;
    private final Clock orologio;

    public SegnalazioneService(SegnalazioneRepository segnalazioni, TrattoStradaleRepository tratti,
                               ControlloAccessi accessi, DiffusoreEventi eventi, Clock orologio) {
        this.segnalazioni = Objects.requireNonNull(segnalazioni);
        this.tratti = Objects.requireNonNull(tratti);
        this.accessi = Objects.requireNonNull(accessi);
        this.eventi = Objects.requireNonNull(eventi);
        this.orologio = Objects.requireNonNull(orologio);
    }

    public Segnalazione inviaSegnalazione(Utente attore, long idTratto, TipoSegnalazione tipo,
                                          Coordinate posizione, String descrizione) {
        accessi.verifica(attore, Azione.INVIARE_SEGNALAZIONE);
        tratti.trovaPerId(idTratto)
                .orElseThrow(() -> new EntitaNonTrovataException("Tratto stradale", idTratto));

        Segnalazione segnalazione = new Segnalazione(
                segnalazioni.prossimoId(), attore.getId(), idTratto, tipo, posizione,
                descrizione, Instant.now(orologio));

        segnalazioni.salva(segnalazione);
        eventi.diffondi(segnalazione);
        return segnalazione;
    }

    public Segnalazione prendiInCarico(Utente attore, long idSegnalazione) {
        return gestisci(attore, idSegnalazione, Segnalazione::prendiInCarico);
    }

    public Segnalazione respingi(Utente attore, long idSegnalazione, String motivazione) {
        return gestisci(attore, idSegnalazione, s -> s.respingi(motivazione));
    }

    public Segnalazione risolvi(Utente attore, long idSegnalazione) {
        return gestisci(attore, idSegnalazione, Segnalazione::risolvi);
    }

    private Segnalazione gestisci(Utente attore, long idSegnalazione, Consumer<Segnalazione> operazione) {
        accessi.verifica(attore, Azione.GESTIRE_SEGNALAZIONE);
        Segnalazione segnalazione = segnalazioni.trovaPerId(idSegnalazione)
                .orElseThrow(() -> new EntitaNonTrovataException("Segnalazione", idSegnalazione));

        operazione.accept(segnalazione);

        segnalazioni.salva(segnalazione);
        eventi.diffondi(segnalazione);
        return segnalazione;
    }
}
