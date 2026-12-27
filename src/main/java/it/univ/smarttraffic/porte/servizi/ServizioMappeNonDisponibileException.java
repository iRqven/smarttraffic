package it.univ.smarttraffic.porte.servizi;

public class ServizioMappeNonDisponibileException extends RuntimeException {

    public ServizioMappeNonDisponibileException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }

    public ServizioMappeNonDisponibileException(String messaggio) {
        super(messaggio);
    }
}
