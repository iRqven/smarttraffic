package it.univ.smarttraffic.porte.repository;

import it.univ.smarttraffic.dominio.intervento.Intervento;

import java.util.Optional;

public interface InterventoRepository {

    Optional<Intervento> trovaPerId(long id);

    void salva(Intervento intervento);

    Pagina<Intervento> cerca(FiltroInterventi filtro, RichiestaPagina pagina);

    long prossimoId();
}
