package it.univ.smarttraffic.applicazione.sicurezza;

import it.univ.smarttraffic.dominio.utente.Utente;

import java.util.Objects;

public final class ControlloAccessi {

    private final PoliticaAutorizzazione politica;

    public ControlloAccessi(PoliticaAutorizzazione politica) {
        this.politica = Objects.requireNonNull(politica, "La politica di autorizzazione è obbligatoria");
    }

    public boolean consente(Utente utente, Azione azione) {
        Objects.requireNonNull(azione, "L'azione è obbligatoria");
        return utente != null && politica.consente(utente.getRuolo(), azione);
    }

    public void verifica(Utente utente, Azione azione) {
        if (!consente(utente, azione)) {
            String chi = utente == null
                    ? "Un visitatore non autenticato"
                    : "L'utente " + utente.getId() + " (" + utente.getRuolo() + ")";
            throw new AccessoNegatoException(chi + " non è autorizzato a eseguire l'azione " + azione);
        }
    }
}
