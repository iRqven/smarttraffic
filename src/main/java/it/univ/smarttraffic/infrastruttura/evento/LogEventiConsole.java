package it.univ.smarttraffic.infrastruttura.evento;

import it.univ.smarttraffic.dominio.evento.EventoDominio;
import it.univ.smarttraffic.dominio.evento.ListenerEventi;
import it.univ.smarttraffic.dominio.intervento.InterventoAssegnato;
import it.univ.smarttraffic.dominio.intervento.InterventoCompletato;
import it.univ.smarttraffic.dominio.rete.StatoTrattoCambiato;
import it.univ.smarttraffic.dominio.segnalazione.SegnalazioneAggiornata;

import java.io.PrintStream;
import java.util.Objects;

public final class LogEventiConsole implements ListenerEventi<EventoDominio> {

    private final PrintStream out;

    public LogEventiConsole(PrintStream out) {
        this.out = Objects.requireNonNull(out, "Il flusso di uscita è obbligatorio");
    }

    @Override
    public void gestisci(EventoDominio evento) {
        out.println("  [evento] " + descrivi(evento));
    }

    private static String descrivi(EventoDominio evento) {
        return switch (evento) {
            case StatoTrattoCambiato e -> "StatoTrattoCambiato: tratto " + e.idTratto() + " "
                    + e.statoPrecedente() + " -> " + e.nuovoStato();
            case SegnalazioneAggiornata e -> "SegnalazioneAggiornata: segnalazione " + e.idSegnalazione() + " "
                    + e.statoPrecedente().nome() + " -> " + e.nuovoStato().nome();
            case InterventoAssegnato e -> "InterventoAssegnato: intervento " + e.idIntervento()
                    + " -> squadra " + e.idSquadra();
            case InterventoCompletato e -> "InterventoCompletato: intervento " + e.idIntervento()
                    + " (segnalazioni collegate: " + e.idSegnalazioni().size() + ")";
            default -> evento.toString();
        };
    }
}
