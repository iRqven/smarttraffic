package it.univ.smarttraffic.applicazione.comune;

public class EntitaNonTrovataException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EntitaNonTrovataException(String tipoEntita, Object id) {
        super(tipoEntita + " non trovato/a: " + id);
    }
}
