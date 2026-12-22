package it.univ.smarttraffic.dominio.utente;

import it.univ.smarttraffic.dominio.comune.Email;

import java.util.Objects;

public final class Utente {

    private final long id;
    private final String nome;
    private final Email email;
    private final Ruolo ruolo;

    public Utente(long id, String nome, Email email, Ruolo ruolo) {
        Objects.requireNonNull(nome, "Il nome è obbligatorio");
        if (nome.isBlank()) {
            throw new IllegalArgumentException("Il nome dell'utente non può essere vuoto");
        }
        this.id = id;
        this.nome = nome.strip();
        this.email = Objects.requireNonNull(email, "L'e-mail è obbligatoria");
        this.ruolo = Objects.requireNonNull(ruolo, "Il ruolo è obbligatorio");
    }

    public Utente conRuolo(Ruolo nuovoRuolo) {
        return new Utente(id, nome, email, nuovoRuolo);
    }

    public long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Email getEmail() {
        return email;
    }

    public Ruolo getRuolo() {
        return ruolo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Utente altro)) {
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
        return "Utente[id=" + id + ", nome=" + nome + ", ruolo=" + ruolo + "]";
    }
}
