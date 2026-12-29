package it.univ.smarttraffic.applicazione.rete;

import it.univ.smarttraffic.dominio.rete.TrattoStradale;

import java.util.Objects;

public record EsitoLettura(TrattoStradale tratto, boolean statoCambiato) {

    public EsitoLettura {
        Objects.requireNonNull(tratto, "Il tratto è obbligatorio");
    }
}
