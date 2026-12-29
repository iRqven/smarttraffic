package it.univ.smarttraffic.applicazione.comune;

public class ConflittoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ConflittoException(String messaggio) {
        super(messaggio);
    }
}
