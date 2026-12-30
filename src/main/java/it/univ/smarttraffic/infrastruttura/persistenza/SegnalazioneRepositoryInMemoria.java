package it.univ.smarttraffic.infrastruttura.persistenza;

import it.univ.smarttraffic.dominio.segnalazione.Segnalazione;
import it.univ.smarttraffic.porte.repository.FiltroSegnalazioni;
import it.univ.smarttraffic.porte.repository.Pagina;
import it.univ.smarttraffic.porte.repository.RichiestaPagina;
import it.univ.smarttraffic.porte.repository.SegnalazioneRepository;

import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;

public final class SegnalazioneRepositoryInMemoria implements SegnalazioneRepository {

    private final ArchivioInMemoria<Segnalazione> archivio = new ArchivioInMemoria<>();

    @Override
    public Optional<Segnalazione> trovaPerId(long id) {
        return archivio.trova(id);
    }

    @Override
    public void salva(Segnalazione segnalazione) {
        Objects.requireNonNull(segnalazione, "La segnalazione è obbligatoria");
        archivio.salva(segnalazione.getId(), segnalazione);
    }

    @Override
    public Pagina<Segnalazione> cerca(FiltroSegnalazioni filtro, RichiestaPagina pagina) {
        Objects.requireNonNull(filtro, "Il filtro è obbligatorio");
        var risultati = archivio.tutti().stream()
                .filter(s -> filtro.stato() == null || filtro.stato().corrisponde(s.getStato()))
                .filter(s -> filtro.idTratto() == null || s.getIdTratto() == filtro.idTratto())
                .filter(s -> filtro.idAutore() == null || s.getIdAutore() == filtro.idAutore())
                .sorted(Comparator.comparing(Segnalazione::getDataInvio)
                        .thenComparingLong(Segnalazione::getId).reversed())
                .toList();
        return Pagina.estraiDa(risultati, pagina);
    }

    @Override
    public long prossimoId() {
        return archivio.prossimoId();
    }
}
