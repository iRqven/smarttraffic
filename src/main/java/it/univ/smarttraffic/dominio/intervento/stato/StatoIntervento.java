package it.univ.smarttraffic.dominio.intervento.stato;

import it.univ.smarttraffic.dominio.comune.TransizioneNonConsentitaException;

import java.util.Optional;
import java.util.OptionalLong;

// Assegnato, InCorso e Completato portano idSquadra
public sealed interface StatoIntervento
        permits Programmato, Assegnato, InCorso, Completato {

    String nome();

    default boolean isFinale() {
        return false;
    }

    default OptionalLong squadraAssegnata() {
        return OptionalLong.empty();
    }

    default Optional<RapportoFinale> rapportoFinale() {
        return Optional.empty();
    }

    default StatoIntervento assegna(long idSquadra) {
        throw operazioneNonConsentita("assegna");
    }

    default StatoIntervento avvia() {
        throw operazioneNonConsentita("avvia");
    }

    default StatoIntervento completa(RapportoFinale rapporto) {
        throw operazioneNonConsentita("completa");
    }

    private TransizioneNonConsentitaException operazioneNonConsentita(String operazione) {
        return new TransizioneNonConsentitaException(
                "Operazione '" + operazione + "' non consentita nello stato '" + nome() + "'");
    }
}
