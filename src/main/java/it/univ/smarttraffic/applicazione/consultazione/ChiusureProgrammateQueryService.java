package it.univ.smarttraffic.applicazione.consultazione;

import it.univ.smarttraffic.dominio.intervento.Intervento;
import it.univ.smarttraffic.porte.repository.FiltroInterventi;
import it.univ.smarttraffic.porte.repository.InterventoRepository;
import it.univ.smarttraffic.porte.repository.Pagina;
import it.univ.smarttraffic.porte.repository.RichiestaPagina;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class ChiusureProgrammateQueryService {

    private static final List<FiltroInterventi.Stato> STATI_APERTI = List.of(
            FiltroInterventi.Stato.PROGRAMMATO, FiltroInterventi.Stato.ASSEGNATO, FiltroInterventi.Stato.IN_CORSO);

    private final InterventoRepository interventi;

    public ChiusureProgrammateQueryService(InterventoRepository interventi) {
        this.interventi = Objects.requireNonNull(interventi);
    }

    public List<Intervento> elenca() {
        List<Intervento> risultato = new ArrayList<>();
        for (FiltroInterventi.Stato stato : STATI_APERTI) {
            int numeroPagina = 0;
            Pagina<Intervento> pagina;
            do {
                pagina = interventi.cerca(new FiltroInterventi(stato, null, null),
                        new RichiestaPagina(numeroPagina++, RichiestaPagina.DIMENSIONE_MASSIMA));
                risultato.addAll(pagina.elementi());
            } while (numeroPagina < pagina.totalePagine());
        }
        risultato.sort(Comparator.comparing((Intervento i) -> i.getPeriodo().inizio()).thenComparingLong(Intervento::getId));
        return risultato;
    }
}
