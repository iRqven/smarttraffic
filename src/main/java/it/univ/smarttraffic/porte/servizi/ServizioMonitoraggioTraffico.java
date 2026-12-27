package it.univ.smarttraffic.porte.servizi;

import it.univ.smarttraffic.dominio.comune.IdOsm;
import it.univ.smarttraffic.dominio.traffico.Misurazione;

import java.util.Optional;

public interface ServizioMonitoraggioTraffico {

    Optional<Misurazione> ultimaMisurazione(IdOsm riferimentoTratto);
}
