package it.univ.smarttraffic.porte.repository;

import it.univ.smarttraffic.dominio.segnalazione.Segnalazione;

import java.util.Optional;

public interface SegnalazioneRepository {

    Optional<Segnalazione> trovaPerId(long id);

    void salva(Segnalazione segnalazione);

    Pagina<Segnalazione> cerca(FiltroSegnalazioni filtro, RichiestaPagina pagina);

    long prossimoId();
}
