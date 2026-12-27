package it.univ.smarttraffic.porte.repository;

import it.univ.smarttraffic.dominio.comune.Email;
import it.univ.smarttraffic.dominio.utente.Utente;

import java.util.List;
import java.util.Optional;

// Le credenziali (hash della password) non fanno parte di Utente e hanno una porta separata, CredenzialiRepository
public interface UtenteRepository {

    Optional<Utente> trovaPerId(long id);

    Optional<Utente> trovaPerEmail(Email email);

    List<Utente> trovaTutti();

    long prossimoId();

    void salva(Utente utente);
}
