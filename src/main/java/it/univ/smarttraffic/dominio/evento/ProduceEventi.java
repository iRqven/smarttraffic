package it.univ.smarttraffic.dominio.evento;

import java.util.List;

public interface ProduceEventi {

    // Restituisce gli eventi accumulati dall'ultima chiamata, in ordine cronologico, e svuota il registro dell'entità
    List<EventoDominio> prelevaEventi();
}
