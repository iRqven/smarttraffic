package it.univ.smarttraffic.applicazione.notifiche;

import it.univ.smarttraffic.dominio.evento.ListenerEventi;
import it.univ.smarttraffic.dominio.segnalazione.SegnalazioneAggiornata;
import it.univ.smarttraffic.dominio.segnalazione.stato.Inviata;
import it.univ.smarttraffic.dominio.segnalazione.stato.InVerifica;
import it.univ.smarttraffic.dominio.segnalazione.stato.Respinta;
import it.univ.smarttraffic.dominio.segnalazione.stato.Risolta;
import it.univ.smarttraffic.dominio.segnalazione.stato.StatoSegnalazione;
import it.univ.smarttraffic.dominio.utente.Utente;
import it.univ.smarttraffic.porte.repository.UtenteRepository;
import it.univ.smarttraffic.porte.servizi.Notifica;
import it.univ.smarttraffic.porte.servizi.ServizioNotifiche;

import java.util.Objects;
import java.util.Optional;

public class NotificaSegnalazioneListener implements ListenerEventi<SegnalazioneAggiornata> {

    private final UtenteRepository utenti;
    private final ServizioNotifiche notifiche;

    public NotificaSegnalazioneListener(UtenteRepository utenti, ServizioNotifiche notifiche) {
        this.utenti = Objects.requireNonNull(utenti);
        this.notifiche = Objects.requireNonNull(notifiche);
    }

    @Override
    public void gestisci(SegnalazioneAggiornata evento) {
        Optional<Utente> autore = utenti.trovaPerId(evento.idAutore());
        if (autore.isEmpty()) {
            return;
        }
        notifiche.invia(new Notifica(
                autore.get().getEmail(),
                "SmartTraffic - segnalazione n. " + evento.idSegnalazione() + ": " + evento.nuovoStato().nome(),
                testo(evento.idSegnalazione(), evento.nuovoStato())));
    }

    private static String testo(long idSegnalazione, StatoSegnalazione nuovoStato) {
        String prefisso = "La tua segnalazione n. " + idSegnalazione;
        return switch (nuovoStato) {
            case Inviata i -> prefisso + " è stata ricevuta.";
            case InVerifica v -> prefisso + " è stata presa in carico ed è in fase di verifica.";
            case Risolta r -> prefisso + " è stata risolta. Grazie per il contributo.";
            case Respinta r -> prefisso + " è stata respinta. Motivazione: " + r.motivazione();
        };
    }
}
