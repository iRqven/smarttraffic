package it.univ.smarttraffic.dominio.comune;

public class TransizioneNonConsentitaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public TransizioneNonConsentitaException(String messaggio) {
        super(messaggio);
    }
}
