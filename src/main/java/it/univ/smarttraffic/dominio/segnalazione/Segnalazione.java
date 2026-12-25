package it.univ.smarttraffic.dominio.segnalazione;

import it.univ.smarttraffic.dominio.comune.Coordinate;
import it.univ.smarttraffic.dominio.comune.TransizioneNonConsentitaException;
import it.univ.smarttraffic.dominio.evento.EventoDominio;
import it.univ.smarttraffic.dominio.evento.ProduceEventi;
import it.univ.smarttraffic.dominio.evento.RegistroEventi;
import it.univ.smarttraffic.dominio.segnalazione.stato.Inviata;
import it.univ.smarttraffic.dominio.segnalazione.stato.StatoSegnalazione;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.OptionalLong;

public class Segnalazione implements ProduceEventi {

    private final long id;
    private final long idAutore;
    private final long idTratto;
    private final TipoSegnalazione tipo;
    private final Coordinate posizione;
    private final String descrizione;
    private final Instant dataInvio;
    private final RegistroEventi eventi = new RegistroEventi();

    private StatoSegnalazione stato;
    private Long idIntervento; // null finché non collegata; più segnalazioni possono condividere lo stesso id

    public Segnalazione(long id, long idAutore, long idTratto, TipoSegnalazione tipo,
                        Coordinate posizione, String descrizione, Instant dataInvio) {
        Objects.requireNonNull(descrizione, "La descrizione è obbligatoria");
        if (descrizione.isBlank()) {
            throw new IllegalArgumentException("La descrizione non può essere vuota");
        }
        this.id = id;
        this.idAutore = idAutore;
        this.idTratto = idTratto;
        this.tipo = Objects.requireNonNull(tipo, "Il tipo è obbligatorio");
        this.posizione = Objects.requireNonNull(posizione, "La posizione è obbligatoria");
        this.descrizione = descrizione.strip();
        this.dataInvio = Objects.requireNonNull(dataInvio, "La data di invio è obbligatoria");
        this.stato = new Inviata();
    }


    public void prendiInCarico() {
        transita(stato.prendiInCarico());
    }

    public void risolvi() {
        transita(stato.risolvi());
    }

    public void respingi(String motivazione) {
        transita(stato.respingi(motivazione));
    }

    private void transita(StatoSegnalazione nuovoStato) {
        StatoSegnalazione precedente = stato;
        stato = nuovoStato;
        eventi.registra(new SegnalazioneAggiornata(id, idAutore, precedente, nuovoStato));
    }

    // Possibile solo durante la verifica e una sola volta
    public void collegaAIntervento(long idIntervento) {
        if (!stato.consenteCollegamentoIntervento()) {
            throw new TransizioneNonConsentitaException(
                    "Impossibile collegare un intervento a una segnalazione nello stato '"
                            + stato.nome() + "'");
        }
        if (this.idIntervento != null) {
            throw new TransizioneNonConsentitaException(
                    "La segnalazione è già collegata all'intervento " + this.idIntervento);
        }
        this.idIntervento = idIntervento;
    }

    @Override
    public List<EventoDominio> prelevaEventi() {
        return eventi.preleva();
    }


    public long getId() {
        return id;
    }

    public long getIdAutore() {
        return idAutore;
    }

    public long getIdTratto() {
        return idTratto;
    }

    public TipoSegnalazione getTipo() {
        return tipo;
    }

    public Coordinate getPosizione() {
        return posizione;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public Instant getDataInvio() {
        return dataInvio;
    }

    public StatoSegnalazione getStato() {
        return stato;
    }

    public OptionalLong getIdIntervento() {
        return idIntervento == null ? OptionalLong.empty() : OptionalLong.of(idIntervento);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Segnalazione altra)) {
            return false;
        }
        return id == altra.id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }

    @Override
    public String toString() {
        return "Segnalazione[id=" + id + ", tipo=" + tipo + ", stato=" + stato.nome() + "]";
    }
}
