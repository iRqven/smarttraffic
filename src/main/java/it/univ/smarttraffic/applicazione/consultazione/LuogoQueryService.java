package it.univ.smarttraffic.applicazione.consultazione;

import it.univ.smarttraffic.dominio.mappa.LuogoInteresse;
import it.univ.smarttraffic.dominio.mappa.TipoLuogo;
import it.univ.smarttraffic.porte.repository.LuogoInteresseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class LuogoQueryService {

    private final LuogoInteresseRepository luoghi;

    public LuogoQueryService(LuogoInteresseRepository luoghi) {
        this.luoghi = Objects.requireNonNull(luoghi);
    }

    public List<LuogoInteresse> elenca(TipoLuogo tipo) {
        return luoghi.trovaTutti().stream()
                .filter(l -> tipo == null || l.tipo() == tipo)
                .toList();
    }
}
