package it.univ.smarttraffic.applicazione.utenti;

// Il messaggio è volutamente unico, così chi sbaglia non scopre quali indirizzi sono registrati
public class CredenzialiErrateException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CredenzialiErrateException() {
        super("E-mail o password non corretti");
    }
}
