package it.univ.smarttraffic.porte.repository;

import it.univ.smarttraffic.dominio.comune.IdOsm;
import it.univ.smarttraffic.dominio.rete.TrattoStradale;

import java.util.List;
import java.util.Optional;

public interface TrattoStradaleRepository {

    Optional<TrattoStradale> trovaPerId(long id);

    Optional<TrattoStradale> trovaPerIdOsm(IdOsm idOsm);

    List<TrattoStradale> trovaTutti();

    void salva(TrattoStradale tratto);

    long prossimoId();
}
