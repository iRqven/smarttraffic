package it.univ.smarttraffic.infrastruttura.sensori;

import it.univ.smarttraffic.dominio.comune.IdOsm;
import it.univ.smarttraffic.dominio.traffico.Misurazione;
import it.univ.smarttraffic.porte.servizi.ServizioMonitoraggioTraffico;

import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

// La classe è sincronizzata, quindi utilizzabile da più thread
public final class ServizioMonitoraggioTrafficoSimulato implements ServizioMonitoraggioTraffico {

    static final double VELOCITA_MIN_KMH = 5.0;
    static final double VELOCITA_MAX_KMH = 60.0;
    static final int FLUSSO_MIN = 100;
    static final int FLUSSO_MAX = 1500;

    private final Random random;
    private final Clock orologio;
    private final Map<IdOsm, Misurazione> impostate = new HashMap<>();

    public ServizioMonitoraggioTrafficoSimulato(Random random, Clock orologio) {
        this.random = Objects.requireNonNull(random, "Il generatore casuale è obbligatorio");
        this.orologio = Objects.requireNonNull(orologio, "L'orologio è obbligatorio");
    }

    @Override
    public synchronized Optional<Misurazione> ultimaMisurazione(IdOsm riferimentoTratto) {
        Objects.requireNonNull(riferimentoTratto, "Il riferimento del tratto è obbligatorio");
        Instant ora = Instant.now(orologio);

        Misurazione impostata = impostate.get(riferimentoTratto);
        if (impostata != null) {
            return Optional.of(new Misurazione(impostata.velocitaMediaKmh(), impostata.flussoVeicoliOra(), ora));
        }
        double velocita = VELOCITA_MIN_KMH + random.nextDouble() * (VELOCITA_MAX_KMH - VELOCITA_MIN_KMH);
        int flusso = FLUSSO_MIN + random.nextInt(FLUSSO_MAX - FLUSSO_MIN + 1);
        return Optional.of(new Misurazione(Math.round(velocita * 10) / 10.0, flusso, ora));
    }

    public synchronized void impostaLettura(IdOsm riferimentoTratto, double velocitaMediaKmh, int flussoVeicoliOra) {
        Objects.requireNonNull(riferimentoTratto, "Il riferimento del tratto è obbligatorio");
        impostate.put(riferimentoTratto, new Misurazione(velocitaMediaKmh, flussoVeicoliOra, Instant.EPOCH));
    }

    public synchronized void annullaLettura(IdOsm riferimentoTratto) {
        impostate.remove(Objects.requireNonNull(riferimentoTratto, "Il riferimento del tratto è obbligatorio"));
    }
}
