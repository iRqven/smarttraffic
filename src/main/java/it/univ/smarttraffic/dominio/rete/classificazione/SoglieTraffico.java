package it.univ.smarttraffic.dominio.rete.classificazione;

public record SoglieTraffico(double regolare, double rallentato) {

    public SoglieTraffico {
        // La forma "!(a && b && c)" rifiuta anche NaN.
        if (!(rallentato > 0 && rallentato < regolare && regolare <= 1.0)) {
            throw new IllegalArgumentException(
                    "Soglie non valide: serve 0 < rallentato < regolare <= 1, ricevuto rallentato="
                            + rallentato + ", regolare=" + regolare);
        }
    }

    public static SoglieTraffico predefinite() {
        return new SoglieTraffico(ClassificatorePerSoglieVelocita.SOGLIA_REGOLARE_PREDEFINITA,
                ClassificatorePerSoglieVelocita.SOGLIA_RALLENTATO_PREDEFINITA);
    }
}
