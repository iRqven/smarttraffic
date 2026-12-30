package it.univ.smarttraffic.applicazione.consultazione;

import it.univ.smarttraffic.applicazione.comune.EntitaNonTrovataException;
import it.univ.smarttraffic.applicazione.sicurezza.Azione;
import it.univ.smarttraffic.applicazione.sicurezza.ControlloAccessi;
import it.univ.smarttraffic.dominio.segnalazione.Segnalazione;
import it.univ.smarttraffic.dominio.utente.Utente;
import it.univ.smarttraffic.porte.repository.FiltroSegnalazioni;
import it.univ.smarttraffic.porte.repository.Pagina;
import it.univ.smarttraffic.porte.repository.RichiestaPagina;
import it.univ.smarttraffic.porte.repository.SegnalazioneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class SegnalazioneQueryService {

    private final SegnalazioneRepository segnalazioni;
    private final ControlloAccessi accessi;

    public SegnalazioneQueryService(SegnalazioneRepository segnalazioni, ControlloAccessi accessi) {
        this.segnalazioni = Objects.requireNonNull(segnalazioni);
        this.accessi = Objects.requireNonNull(accessi);
    }

    public Pagina<Segnalazione> elenca(Utente attore, FiltroSegnalazioni filtro, RichiestaPagina pagina) {
        Objects.requireNonNull(filtro, "Il filtro è obbligatorio");
        Objects.requireNonNull(pagina, "La pagina è obbligatoria");
        FiltroSegnalazioni effettivo = filtro;
        if (!accessi.consente(attore, Azione.CONSULTARE_SEGNALAZIONI)) {
            accessi.verifica(attore, Azione.CONSULTARE_PROPRIE_SEGNALAZIONI);
            effettivo = filtro.soloDi(attore.getId());
        }
        return segnalazioni.cerca(effettivo, pagina);
    }

    public Segnalazione dettaglio(Utente attore, long id) {
        boolean vedeTutto = accessi.consente(attore, Azione.CONSULTARE_SEGNALAZIONI);
        if (!vedeTutto) {
            accessi.verifica(attore, Azione.CONSULTARE_PROPRIE_SEGNALAZIONI);
        }
        return segnalazioni.trovaPerId(id)
                .filter(s -> vedeTutto || s.getIdAutore() == attore.getId())
                .orElseThrow(() -> new EntitaNonTrovataException("Segnalazione", id));
    }
}
