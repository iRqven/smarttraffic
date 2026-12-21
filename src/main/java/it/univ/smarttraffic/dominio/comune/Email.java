package it.univ.smarttraffic.dominio.comune;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public record Email(String indirizzo) {

    private static final Pattern FORMATO = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    public Email {
        Objects.requireNonNull(indirizzo, "L'indirizzo e-mail è obbligatorio");
        indirizzo = indirizzo.trim().toLowerCase(Locale.ROOT);
        if (!FORMATO.matcher(indirizzo).matches()) {
            throw new IllegalArgumentException("Indirizzo e-mail non valido: " + indirizzo);
        }
    }

    @Override
    public String toString() {
        return indirizzo;
    }
}
