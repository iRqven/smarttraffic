package it.univ.smarttraffic.infrastruttura.persistenza;

import it.univ.smarttraffic.dominio.comune.Email;
import it.univ.smarttraffic.dominio.utente.Utente;
import it.univ.smarttraffic.porte.repository.UtenteRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class UtenteRepositoryInMemoria implements UtenteRepository {

    private final ArchivioInMemoria<Utente> archivio = new ArchivioInMemoria<>();

    @Override
    public Optional<Utente> trovaPerId(long id) {
        return archivio.trova(id);
    }

    @Override
    public Optional<Utente> trovaPerEmail(Email email) {
        Objects.requireNonNull(email, "L'e-mail è obbligatoria");
        return archivio.tutti().stream().filter(u -> u.getEmail().equals(email)).findFirst();
    }

    @Override
    public List<Utente> trovaTutti() {
        return archivio.tutti();
    }

    @Override
    public long prossimoId() {
        return archivio.prossimoId();
    }

    @Override
    public void salva(Utente utente) {
        Objects.requireNonNull(utente, "L'utente è obbligatorio");
        archivio.salva(utente.getId(), utente);
    }
}
