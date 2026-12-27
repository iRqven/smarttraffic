package it.univ.smarttraffic.porte.servizi;

import it.univ.smarttraffic.dominio.comune.Email;

import java.util.Objects;

public record Notifica(Email destinatario, String oggetto, String testo) {

    public Notifica {
        Objects.requireNonNull(destinatario, "Il destinatario è obbligatorio");
        Objects.requireNonNull(oggetto, "L'oggetto è obbligatorio");
        Objects.requireNonNull(testo, "Il testo è obbligatorio");
        oggetto = oggetto.strip();
        testo = testo.strip();
        if (oggetto.isEmpty()) {
            throw new IllegalArgumentException("L'oggetto non può essere vuoto");
        }
        if (testo.isEmpty()) {
            throw new IllegalArgumentException("Il testo non può essere vuoto");
        }
    }
}
