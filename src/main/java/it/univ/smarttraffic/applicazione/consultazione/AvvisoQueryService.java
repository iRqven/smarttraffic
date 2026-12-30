package it.univ.smarttraffic.applicazione.consultazione;

import it.univ.smarttraffic.dominio.avviso.AvvisoPubblico;
import it.univ.smarttraffic.porte.repository.AvvisoPubblicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class AvvisoQueryService {

    private final AvvisoPubblicoRepository avvisi;

    public AvvisoQueryService(AvvisoPubblicoRepository avvisi) {
        this.avvisi = Objects.requireNonNull(avvisi);
    }

    public List<AvvisoPubblico> elenca() {
        return avvisi.trovaTuttiRecentiPerPrimi();
    }
}
