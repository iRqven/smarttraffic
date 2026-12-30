package it.univ.smarttraffic.infrastruttura.persistenza;

import it.univ.smarttraffic.dominio.comune.IdOsm;
import it.univ.smarttraffic.dominio.rete.TrattoStradale;
import it.univ.smarttraffic.porte.repository.TrattoStradaleRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class TrattoStradaleRepositoryInMemoria implements TrattoStradaleRepository {

    private final ArchivioInMemoria<TrattoStradale> archivio = new ArchivioInMemoria<>();

    @Override
    public Optional<TrattoStradale> trovaPerId(long id) {
        return archivio.trova(id);
    }

    @Override
    public Optional<TrattoStradale> trovaPerIdOsm(IdOsm idOsm) {
        Objects.requireNonNull(idOsm, "L'id OSM è obbligatorio");
        return archivio.tutti().stream()
                .filter(tratto -> tratto.getIdOsm().equals(idOsm))
                .findFirst();
    }

    @Override
    public List<TrattoStradale> trovaTutti() {
        return archivio.tutti();
    }

    @Override
    public void salva(TrattoStradale tratto) {
        Objects.requireNonNull(tratto, "Il tratto è obbligatorio");
        archivio.salva(tratto.getId(), tratto);
    }

    @Override
    public long prossimoId() {
        return archivio.prossimoId();
    }
}
