package it.univ.smarttraffic.porte.repository;

public record RichiestaPagina(int pagina, int dimensione) {

    public static final int DIMENSIONE_PREDEFINITA = 20;
    public static final int DIMENSIONE_MASSIMA = 100;

    public RichiestaPagina {
        if (pagina < 0) {
            throw new IllegalArgumentException("La pagina parte da 0 (ricevuto: " + pagina + ")");
        }
        if (dimensione < 1 || dimensione > DIMENSIONE_MASSIMA) {
            throw new IllegalArgumentException("La dimensione della pagina deve essere tra 1 e "
                    + DIMENSIONE_MASSIMA + " (ricevuto: " + dimensione + ")");
        }
    }

    public static RichiestaPagina primaPagina() {
        return new RichiestaPagina(0, DIMENSIONE_PREDEFINITA);
    }

    public long scostamento() {
        return (long) pagina * dimensione;
    }
}
