package it.univ.smarttraffic.dominio.segnalazione.stato;

import it.univ.smarttraffic.dominio.comune.TransizioneNonConsentitaException;

public sealed interface StatoSegnalazione
        permits Inviata, InVerifica, Risolta, Respinta {

    String nome();

    default boolean isFinale() {
        return false;
    }

    default boolean consenteCollegamentoIntervento() {
        return false;
    }

    default StatoSegnalazione prendiInCarico() {
        throw operazioneNonConsentita("prendiInCarico");
    }

    default StatoSegnalazione risolvi() {
        throw operazioneNonConsentita("risolvi");
    }

    default StatoSegnalazione respingi(String motivazione) {
        throw operazioneNonConsentita("respingi");
    }

    private TransizioneNonConsentitaException operazioneNonConsentita(String operazione) {
        return new TransizioneNonConsentitaException(
                "Operazione '" + operazione + "' non consentita nello stato '" + nome() + "'");
    }
}
