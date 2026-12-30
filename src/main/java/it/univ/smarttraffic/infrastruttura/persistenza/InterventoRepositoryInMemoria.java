package it.univ.smarttraffic.infrastruttura.persistenza;

import it.univ.smarttraffic.dominio.intervento.Intervento;
import it.univ.smarttraffic.porte.repository.FiltroInterventi;
import it.univ.smarttraffic.porte.repository.InterventoRepository;
import it.univ.smarttraffic.porte.repository.Pagina;
import it.univ.smarttraffic.porte.repository.RichiestaPagina;

import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;

public final class InterventoRepositoryInMemoria implements InterventoRepository {

    private final ArchivioInMemoria<Intervento> archivio = new ArchivioInMemoria<>();

    @Override
    public Optional<Intervento> trovaPerId(long id) {
        return archivio.trova(id);
    }

    @Override
    public void salva(Intervento intervento) {
        Objects.requireNonNull(intervento, "L'intervento è obbligatorio");
        archivio.salva(intervento.getId(), intervento);
    }

    @Override
    public Pagina<Intervento> cerca(FiltroInterventi filtro, RichiestaPagina pagina) {
        Objects.requireNonNull(filtro, "Il filtro è obbligatorio");
        var risultati = archivio.tutti().stream()
                .filter(i -> filtro.stato() == null || filtro.stato().corrisponde(i.getStato()))
                .filter(i -> filtro.idTratto() == null || i.getIdTratto() == filtro.idTratto())
                .filter(i -> filtro.idSquadre() == null
                        || (i.getIdSquadra().isPresent() && filtro.idSquadre().contains(i.getIdSquadra().getAsLong())))
                .sorted(Comparator.comparing((Intervento i) -> i.getPeriodo().inizio())
                        .thenComparingLong(Intervento::getId).reversed())
                .toList();
        return Pagina.estraiDa(risultati, pagina);
    }

    @Override
    public long prossimoId() {
        return archivio.prossimoId();
    }
}
