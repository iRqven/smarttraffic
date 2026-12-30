package it.univ.smarttraffic.applicazione.consultazione;

import it.univ.smarttraffic.applicazione.sicurezza.Azione;
import it.univ.smarttraffic.applicazione.sicurezza.ControlloAccessi;
import it.univ.smarttraffic.dominio.utente.SquadraOperativa;
import it.univ.smarttraffic.dominio.utente.Utente;
import it.univ.smarttraffic.porte.repository.FiltroInterventi;
import it.univ.smarttraffic.porte.repository.InterventoRepository;
import it.univ.smarttraffic.porte.repository.RichiestaPagina;
import it.univ.smarttraffic.porte.repository.SquadraOperativaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class SquadraQueryService {

    private final SquadraOperativaRepository squadre;
    private final InterventoRepository interventi;
    private final ControlloAccessi accessi;

    public record SquadraConCarico(SquadraOperativa squadra, long interventiAttivi) {
    }

    public SquadraQueryService(SquadraOperativaRepository squadre, InterventoRepository interventi,
                               ControlloAccessi accessi) {
        this.squadre = Objects.requireNonNull(squadre);
        this.interventi = Objects.requireNonNull(interventi);
        this.accessi = Objects.requireNonNull(accessi);
    }

    public List<SquadraConCarico> elenca(Utente attore) {
        accessi.verifica(attore, Azione.CONSULTARE_SQUADRE);
        return squadre.trovaTutte().stream()
                .map(s -> new SquadraConCarico(s, carico(s.getId())))
                .sorted(Comparator.comparingLong(SquadraConCarico::interventiAttivi)
                        .thenComparingLong(c -> c.squadra().getId()))
                .toList();
    }

    private long carico(long idSquadra) {
        RichiestaPagina unaRiga = new RichiestaPagina(0, 1);
        Set<Long> questaSquadra = Set.of(idSquadra);
        return interventi.cerca(new FiltroInterventi(FiltroInterventi.Stato.ASSEGNATO, null, questaSquadra), unaRiga)
                .totaleElementi()
                + interventi.cerca(new FiltroInterventi(FiltroInterventi.Stato.IN_CORSO, null, questaSquadra), unaRiga)
                .totaleElementi();
    }
}
