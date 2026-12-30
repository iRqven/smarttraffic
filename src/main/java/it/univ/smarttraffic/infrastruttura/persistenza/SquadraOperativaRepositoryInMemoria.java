package it.univ.smarttraffic.infrastruttura.persistenza;

import it.univ.smarttraffic.dominio.utente.SquadraOperativa;
import it.univ.smarttraffic.porte.repository.SquadraOperativaRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class SquadraOperativaRepositoryInMemoria implements SquadraOperativaRepository {

    private final ArchivioInMemoria<SquadraOperativa> archivio = new ArchivioInMemoria<>();

    @Override
    public Optional<SquadraOperativa> trovaPerId(long id) {
        return archivio.trova(id);
    }

    @Override
    public List<SquadraOperativa> trovaTutte() {
        return archivio.tutti().stream().sorted(java.util.Comparator.comparingLong(SquadraOperativa::getId)).toList();
    }

    @Override
    public List<SquadraOperativa> trovaPerMembro(long idUtente) {
        return archivio.tutti().stream().filter(s -> s.getIdMembri().contains(idUtente)).toList();
    }

    @Override
    public void salva(SquadraOperativa squadra) {
        Objects.requireNonNull(squadra, "La squadra è obbligatoria");
        archivio.salva(squadra.getId(), squadra);
    }
}
