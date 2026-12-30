package it.univ.smarttraffic.applicazione.consultazione;

import it.univ.smarttraffic.applicazione.comune.EntitaNonTrovataException;
import it.univ.smarttraffic.applicazione.sicurezza.Azione;
import it.univ.smarttraffic.applicazione.sicurezza.ControlloAccessi;
import it.univ.smarttraffic.dominio.intervento.Intervento;
import it.univ.smarttraffic.dominio.utente.SquadraOperativa;
import it.univ.smarttraffic.dominio.utente.Utente;
import it.univ.smarttraffic.porte.repository.FiltroInterventi;
import it.univ.smarttraffic.porte.repository.InterventoRepository;
import it.univ.smarttraffic.porte.repository.Pagina;
import it.univ.smarttraffic.porte.repository.RichiestaPagina;
import it.univ.smarttraffic.porte.repository.SquadraOperativaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class InterventoQueryService {

    private final InterventoRepository interventi;
    private final SquadraOperativaRepository squadre;
    private final ControlloAccessi accessi;

    public InterventoQueryService(InterventoRepository interventi, SquadraOperativaRepository squadre,
                                  ControlloAccessi accessi) {
        this.interventi = Objects.requireNonNull(interventi);
        this.squadre = Objects.requireNonNull(squadre);
        this.accessi = Objects.requireNonNull(accessi);
    }

    public Pagina<Intervento> elenca(Utente attore, FiltroInterventi filtro, RichiestaPagina pagina) {
        Objects.requireNonNull(filtro, "Il filtro è obbligatorio");
        Objects.requireNonNull(pagina, "La pagina è obbligatoria");
        FiltroInterventi effettivo = filtro;
        if (!accessi.consente(attore, Azione.CONSULTARE_INTERVENTI)) {
            accessi.verifica(attore, Azione.CONSULTARE_PROPRI_INTERVENTI);
            effettivo = filtro.soloSquadre(squadreDi(attore));
        }
        return interventi.cerca(effettivo, pagina);
    }

    public Intervento dettaglio(Utente attore, long id) {
        boolean vedeTutto = accessi.consente(attore, Azione.CONSULTARE_INTERVENTI);
        if (!vedeTutto) {
            accessi.verifica(attore, Azione.CONSULTARE_PROPRI_INTERVENTI);
        }
        Set<Long> proprie = vedeTutto ? Set.of() : squadreDi(attore);
        return interventi.trovaPerId(id)
                .filter(i -> vedeTutto
                        || (i.getIdSquadra().isPresent() && proprie.contains(i.getIdSquadra().getAsLong())))
                .orElseThrow(() -> new EntitaNonTrovataException("Intervento", id));
    }

    private Set<Long> squadreDi(Utente attore) {
        return squadre.trovaPerMembro(attore.getId()).stream()
                .map(SquadraOperativa::getId).collect(Collectors.toUnmodifiableSet());
    }
}
