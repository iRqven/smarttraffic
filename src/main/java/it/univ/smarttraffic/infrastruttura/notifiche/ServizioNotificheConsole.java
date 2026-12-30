package it.univ.smarttraffic.infrastruttura.notifiche;

import it.univ.smarttraffic.porte.servizi.Notifica;
import it.univ.smarttraffic.porte.servizi.ServizioNotifiche;

import java.io.PrintStream;
import java.util.Objects;

public final class ServizioNotificheConsole implements ServizioNotifiche {

    private final PrintStream out;

    public ServizioNotificheConsole(PrintStream out) {
        this.out = Objects.requireNonNull(out, "Il flusso di uscita è obbligatorio");
    }

    @Override
    public void invia(Notifica notifica) {
        Objects.requireNonNull(notifica, "La notifica è obbligatoria");
        // Un'unica println: le tre righe non si mescolano con quelle di altri thread.
        out.println(String.join(System.lineSeparator(),
                "  [NOTIFICA] a " + notifica.destinatario(),
                "             oggetto: " + notifica.oggetto(),
                "             testo:   " + notifica.testo()));
    }
}
