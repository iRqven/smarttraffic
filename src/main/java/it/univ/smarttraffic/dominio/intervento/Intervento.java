package it.univ.smarttraffic.dominio.intervento;

import it.univ.smarttraffic.dominio.comune.TransizioneNonConsentitaException;
import it.univ.smarttraffic.dominio.evento.EventoDominio;
import it.univ.smarttraffic.dominio.evento.ProduceEventi;
import it.univ.smarttraffic.dominio.evento.RegistroEventi;
import it.univ.smarttraffic.dominio.intervento.stato.Programmato;
import it.univ.smarttraffic.dominio.intervento.stato.RapportoFinale;
import it.univ.smarttraffic.dominio.intervento.stato.StatoIntervento;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.Optional;
import java.util.Set;

public class Intervento implements ProduceEventi {

    private final long id;
    private final long idTratto;
    private final PrioritaIntervento priorita;
    private final PeriodoPianificato periodo;
    private final String motivo;
    private final Set<Long> idSegnalazioni = new LinkedHashSet<>();
    private final RegistroEventi eventi = new RegistroEventi();

    private StatoIntervento stato;

    public static final String MOTIVO_NON_INDICATO = "Non indicato";

    public static final int MOTIVO_LUNGHEZZA_MASSIMA = 500;

    public Intervento(long id, long idTratto, PrioritaIntervento priorita,
                      PeriodoPianificato periodo, String motivo, Set<Long> idSegnalazioni) {
        Objects.requireNonNull(idSegnalazioni, "L'elenco delle segnalazioni è obbligatorio");
        Objects.requireNonNull(motivo, "Il motivo è obbligatorio");
        String motivoPulito = motivo.strip();
        if (motivoPulito.isEmpty()) {
            throw new IllegalArgumentException("Il motivo dell'intervento non può essere vuoto");
        }
        if (motivoPulito.length() > MOTIVO_LUNGHEZZA_MASSIMA) {
            throw new IllegalArgumentException(
                    "Il motivo supera i " + MOTIVO_LUNGHEZZA_MASSIMA + " caratteri: " + motivoPulito.length());
        }
        this.id = id;
        this.idTratto = idTratto;
        this.priorita = Objects.requireNonNull(priorita, "La priorità è obbligatoria");
        this.periodo = Objects.requireNonNull(periodo, "Il periodo pianificato è obbligatorio");
        this.motivo = motivoPulito;
        this.idSegnalazioni.addAll(Set.copyOf(idSegnalazioni));
        this.stato = new Programmato();
    }

    public Intervento(long id, long idTratto, PrioritaIntervento priorita,
                      PeriodoPianificato periodo, Set<Long> idSegnalazioni) {
        this(id, idTratto, priorita, periodo, MOTIVO_NON_INDICATO, idSegnalazioni);
    }

    public Intervento(long id, long idTratto, PrioritaIntervento priorita, PeriodoPianificato periodo) {
        this(id, idTratto, priorita, periodo, Set.of());
    }


    public void assegna(long idSquadra) {
        stato = stato.assegna(idSquadra);
        eventi.registra(new InterventoAssegnato(id, idTratto, idSquadra));
    }

    public void avvia() {
        stato = stato.avvia();
    }

    public void completa(RapportoFinale rapporto) {
        stato = stato.completa(rapporto);
        eventi.registra(new InterventoCompletato(id, idTratto, idSegnalazioni, rapporto));
    }

    public void collegaSegnalazione(long idSegnalazione) {
        if (stato.isFinale()) {
            throw new TransizioneNonConsentitaException(
                    "Impossibile collegare segnalazioni a un intervento nello stato '" + stato.nome() + "'");
        }
        if (!idSegnalazioni.add(idSegnalazione)) {
            throw new TransizioneNonConsentitaException(
                    "La segnalazione " + idSegnalazione + " è già collegata all'intervento " + id);
        }
    }

    @Override
    public List<EventoDominio> prelevaEventi() {
        return eventi.preleva();
    }


    public long getId() {
        return id;
    }

    public long getIdTratto() {
        return idTratto;
    }

    public PrioritaIntervento getPriorita() {
        return priorita;
    }

    public PeriodoPianificato getPeriodo() {
        return periodo;
    }

    public String getMotivo() {
        return motivo;
    }

    public StatoIntervento getStato() {
        return stato;
    }

    public Set<Long> getIdSegnalazioni() {
        return Set.copyOf(idSegnalazioni);
    }

    public OptionalLong getIdSquadra() {
        return stato.squadraAssegnata();
    }

    public Optional<RapportoFinale> getRapportoFinale() {
        return stato.rapportoFinale();
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Intervento altro)) {
            return false;
        }
        return id == altro.id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }

    @Override
    public String toString() {
        return "Intervento[id=" + id + ", tratto=" + idTratto + ", priorita=" + priorita
                + ", stato=" + stato.nome() + "]";
    }
}
