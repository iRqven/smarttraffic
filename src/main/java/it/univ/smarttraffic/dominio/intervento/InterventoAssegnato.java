package it.univ.smarttraffic.dominio.intervento;

import it.univ.smarttraffic.dominio.evento.EventoDominio;

public record InterventoAssegnato(long idIntervento, long idTratto, long idSquadra)
        implements EventoDominio {
}
