package it.univ.smarttraffic.dominio.rete.classificazione;

import it.univ.smarttraffic.dominio.rete.StatoTratto;
import it.univ.smarttraffic.dominio.traffico.Misurazione;

import java.util.Objects;

// La classe è immutabile e quindi condivisibile
public final class ClassificatorePerSoglieVelocita implements ClassificatoreStatoTratto {

    public static final double SOGLIA_REGOLARE_PREDEFINITA = 0.70;

    public static final double SOGLIA_RALLENTATO_PREDEFINITA = 0.40;

    private final double sogliaRegolare;
    private final double sogliaRallentato;

    public ClassificatorePerSoglieVelocita() {
        this(SOGLIA_REGOLARE_PREDEFINITA, SOGLIA_RALLENTATO_PREDEFINITA);
    }

    public ClassificatorePerSoglieVelocita(double sogliaRegolare, double sogliaRallentato) {
        // La forma "!(a && b && c)" rifiuta anche NaN, per cui ogni confronto è falso.
        if (!(sogliaRallentato > 0 && sogliaRallentato < sogliaRegolare && sogliaRegolare <= 1.0)) {
            throw new IllegalArgumentException(
                    "Soglie non valide: serve 0 < rallentato < regolare <= 1, ricevuto rallentato="
                            + sogliaRallentato + ", regolare=" + sogliaRegolare);
        }
        this.sogliaRegolare = sogliaRegolare;
        this.sogliaRallentato = sogliaRallentato;
    }

    @Override
    public StatoTratto classifica(Misurazione misurazione, int limiteVelocitaKmh) {
        Objects.requireNonNull(misurazione, "La misurazione è obbligatoria");
        if (limiteVelocitaKmh <= 0) {
            throw new IllegalArgumentException(
                    "Il limite di velocità deve essere positivo: " + limiteVelocitaKmh);
        }
        double rapporto = misurazione.velocitaMediaKmh() / limiteVelocitaKmh;
        if (rapporto >= sogliaRegolare) {
            return StatoTratto.REGOLARE;
        }
        if (rapporto >= sogliaRallentato) {
            return StatoTratto.RALLENTATO;
        }
        return StatoTratto.CONGESTIONATO;
    }
}
