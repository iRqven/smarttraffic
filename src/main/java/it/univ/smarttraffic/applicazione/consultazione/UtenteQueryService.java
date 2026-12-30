package it.univ.smarttraffic.applicazione.consultazione;

import it.univ.smarttraffic.applicazione.comune.EntitaNonTrovataException;
import it.univ.smarttraffic.applicazione.sicurezza.Azione;
import it.univ.smarttraffic.applicazione.sicurezza.ControlloAccessi;
import it.univ.smarttraffic.dominio.utente.Utente;
import it.univ.smarttraffic.porte.repository.UtenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

// Gli indirizzi e-mail sono dati personali: l'elenco è riservato a chi gestisce gli utenti (il Responsabile) e il dettaglio a lui o all'interessato stesso
@Service
@Transactional(readOnly = true)
public class UtenteQueryService {

    private final UtenteRepository utenti;
    private final ControlloAccessi accessi;

    public UtenteQueryService(UtenteRepository utenti, ControlloAccessi accessi) {
        this.utenti = Objects.requireNonNull(utenti);
        this.accessi = Objects.requireNonNull(accessi);
    }

    public List<Utente> elenca(Utente attore) {
        accessi.verifica(attore, Azione.GESTIRE_UTENTI);
        return utenti.trovaTutti();
    }

    public Utente dettaglio(Utente attore, long id) {
        if (attore == null || attore.getId() != id) {
            accessi.verifica(attore, Azione.GESTIRE_UTENTI);
        }
        return utenti.trovaPerId(id).orElseThrow(() -> new EntitaNonTrovataException("Utente", id));
    }
}
