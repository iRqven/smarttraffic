package it.univ.smarttraffic.dominio.rete.classificazione;

import it.univ.smarttraffic.dominio.rete.StatoTratto;
import it.univ.smarttraffic.dominio.traffico.Misurazione;

// Contratto: l'implementazione restituisce soltanto stati determinabili dai sensori (REGOLARE, RALLENTATO, CONGESTIONATO), mai CHIUSO: la chiusura è una decisione umana
@FunctionalInterface
public interface ClassificatoreStatoTratto {

    StatoTratto classifica(Misurazione misurazione, int limiteVelocitaKmh);
}
