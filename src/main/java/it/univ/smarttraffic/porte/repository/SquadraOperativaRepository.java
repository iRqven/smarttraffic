package it.univ.smarttraffic.porte.repository;

import it.univ.smarttraffic.dominio.utente.SquadraOperativa;

import java.util.List;
import java.util.Optional;

public interface SquadraOperativaRepository {

    Optional<SquadraOperativa> trovaPerId(long id);

    List<SquadraOperativa> trovaTutte();

    List<SquadraOperativa> trovaPerMembro(long idUtente);

    void salva(SquadraOperativa squadra);
}
