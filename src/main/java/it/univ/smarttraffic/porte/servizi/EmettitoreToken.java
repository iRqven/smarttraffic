package it.univ.smarttraffic.porte.servizi;

import it.univ.smarttraffic.dominio.utente.Utente;

import java.util.Optional;

public interface EmettitoreToken {

    String emetti(Utente utente);

    Optional<Long> idUtenteDa(String token);
}
