package it.univ.smarttraffic.dominio.utente;

import it.univ.smarttraffic.dominio.comune.TransizioneNonConsentitaException;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

// riferita da Intervento solo per id
public class SquadraOperativa {

    private final long id;
    private final String nome;
    private final Set<Long> idMembri = new LinkedHashSet<>();
    private DisponibilitaSquadra disponibilita;

    public SquadraOperativa(long id, String nome) {
        Objects.requireNonNull(nome, "Il nome è obbligatorio");
        if (nome.isBlank()) {
            throw new IllegalArgumentException("Il nome della squadra non può essere vuoto");
        }
        this.id = id;
        this.nome = nome.strip();
        this.disponibilita = DisponibilitaSquadra.DISPONIBILE;
    }


    public void impegna() {
        if (disponibilita != DisponibilitaSquadra.DISPONIBILE) {
            throw new TransizioneNonConsentitaException(
                    "La squadra '" + nome + "' non è assegnabile (stato: " + disponibilita + ")");
        }
        disponibilita = DisponibilitaSquadra.IMPEGNATA;
    }

    public void libera() {
        if (disponibilita != DisponibilitaSquadra.IMPEGNATA) {
            throw new TransizioneNonConsentitaException(
                    "La squadra '" + nome + "' non è impegnata (stato: " + disponibilita + ")");
        }
        disponibilita = DisponibilitaSquadra.DISPONIBILE;
    }

    public void sospendi() {
        if (disponibilita != DisponibilitaSquadra.DISPONIBILE) {
            throw new TransizioneNonConsentitaException(
                    "Solo una squadra disponibile può essere sospesa; '" + nome
                            + "' è in stato " + disponibilita);
        }
        disponibilita = DisponibilitaSquadra.NON_DISPONIBILE;
    }

    public void riattiva() {
        if (disponibilita != DisponibilitaSquadra.NON_DISPONIBILE) {
            throw new TransizioneNonConsentitaException(
                    "La squadra '" + nome + "' non è sospesa (stato: " + disponibilita + ")");
        }
        disponibilita = DisponibilitaSquadra.DISPONIBILE;
    }


    public boolean aggiungiMembro(long idUtente) {
        return idMembri.add(idUtente);
    }

    public boolean rimuoviMembro(long idUtente) {
        return idMembri.remove(idUtente);
    }


    public long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public DisponibilitaSquadra getDisponibilita() {
        return disponibilita;
    }

    public boolean isDisponibile() {
        return disponibilita == DisponibilitaSquadra.DISPONIBILE;
    }

    public Set<Long> getIdMembri() {
        return Set.copyOf(idMembri);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SquadraOperativa altra)) {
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
        return "SquadraOperativa[id=" + id + ", nome=" + nome + ", disponibilita=" + disponibilita + "]";
    }
}
