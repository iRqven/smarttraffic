package it.univ.smarttraffic.dominio.avviso;

import java.time.Instant;
import java.util.Objects;

public record AvvisoPubblico(long id, String titolo, String messaggio, Instant dataPubblicazione,
                             GravitaAvviso gravita) {

    public static final int TITOLO_MASSIMO = 200;
    public static final int MESSAGGIO_MASSIMO = 2000;

    public AvvisoPubblico {
        if (id <= 0) {
            throw new IllegalArgumentException("L'identificativo dell'avviso deve essere positivo: " + id);
        }
        Objects.requireNonNull(titolo, "Il titolo è obbligatorio");
        titolo = titolo.strip();
        if (titolo.isEmpty() || titolo.length() > TITOLO_MASSIMO) {
            throw new IllegalArgumentException("Il titolo deve avere da 1 a " + TITOLO_MASSIMO + " caratteri");
        }
        Objects.requireNonNull(messaggio, "Il messaggio è obbligatorio");
        messaggio = messaggio.strip();
        if (messaggio.isEmpty() || messaggio.length() > MESSAGGIO_MASSIMO) {
            throw new IllegalArgumentException("Il messaggio deve avere da 1 a " + MESSAGGIO_MASSIMO + " caratteri");
        }
        Objects.requireNonNull(dataPubblicazione, "La data di pubblicazione è obbligatoria");
        Objects.requireNonNull(gravita, "La gravità è obbligatoria");
    }
}
