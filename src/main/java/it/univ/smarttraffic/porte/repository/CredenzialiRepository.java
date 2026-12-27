package it.univ.smarttraffic.porte.repository;

import java.util.Optional;

public interface CredenzialiRepository {

    void salva(long idUtente, String hashPassword);

    Optional<String> trovaHash(long idUtente);
}
