package it.univ.smarttraffic.dominio.intervento.stato;

public record Programmato() implements StatoIntervento {

    @Override
    public String nome() {
        return "Programmato";
    }

    @Override
    public StatoIntervento assegna(long idSquadra) {
        return new Assegnato(idSquadra);
    }
}
