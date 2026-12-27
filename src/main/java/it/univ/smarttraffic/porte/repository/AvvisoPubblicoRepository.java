package it.univ.smarttraffic.porte.repository;

import it.univ.smarttraffic.dominio.avviso.AvvisoPubblico;

import java.util.List;

public interface AvvisoPubblicoRepository {

    List<AvvisoPubblico> trovaTuttiRecentiPerPrimi();

    long prossimoId();

    void salva(AvvisoPubblico avviso);
}
