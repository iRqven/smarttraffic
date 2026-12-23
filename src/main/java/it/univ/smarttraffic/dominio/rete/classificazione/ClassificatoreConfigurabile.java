package it.univ.smarttraffic.dominio.rete.classificazione;

import it.univ.smarttraffic.dominio.rete.StatoTratto;
import it.univ.smarttraffic.dominio.traffico.Misurazione;

import java.util.Objects;

// Decora un ClassificatorePerSoglieVelocita (immutabile) e lo sostituisce atomicamente quando le soglie cambiano
public final class ClassificatoreConfigurabile implements ClassificatoreStatoTratto {

    private volatile SoglieTraffico soglie;
    private volatile ClassificatorePerSoglieVelocita corrente;

    public ClassificatoreConfigurabile(SoglieTraffico iniziali) {
        impostaSoglie(iniziali);
    }

    public SoglieTraffico soglie() {
        return soglie;
    }

    public synchronized void impostaSoglie(SoglieTraffico nuove) {
        Objects.requireNonNull(nuove, "Le soglie sono obbligatorie");
        this.corrente = new ClassificatorePerSoglieVelocita(nuove.regolare(), nuove.rallentato());
        this.soglie = nuove;
    }

    @Override
    public StatoTratto classifica(Misurazione misurazione, int limiteVelocitaKmh) {
        return corrente.classifica(misurazione, limiteVelocitaKmh);
    }
}
