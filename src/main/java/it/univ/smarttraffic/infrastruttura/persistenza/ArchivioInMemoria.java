package it.univ.smarttraffic.infrastruttura.persistenza;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

final class ArchivioInMemoria<T> {

    private final ConcurrentNavigableMap<Long, T> elementi = new ConcurrentSkipListMap<>();
    private final AtomicLong ultimoId = new AtomicLong();

    Optional<T> trova(long id) {
        return Optional.ofNullable(elementi.get(id));
    }

    void salva(long id, T elemento) {
        elementi.put(id, Objects.requireNonNull(elemento, "L'elemento è obbligatorio"));
        ultimoId.accumulateAndGet(id, Math::max); // il generatore non deve mai restare indietro
    }

    List<T> tutti() {
        return List.copyOf(elementi.values());
    }

    long prossimoId() {
        return ultimoId.incrementAndGet();
    }
}
