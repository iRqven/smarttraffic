package it.univ.smarttraffic.porte.servizi;

import it.univ.smarttraffic.dominio.comune.IdOsm;

import java.util.Optional;

public interface ServizioMappe {

    Optional<DatiTrattoOsm> recuperaTratto(IdOsm idOsm);
}
