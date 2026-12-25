package it.univ.smarttraffic.dominio.segnalazione.stato;

public record Risolta() implements StatoSegnalazione {

    @Override
    public String nome() {
        return "Risolta";
    }

    @Override
    public boolean isFinale() {
        return true;
    }
}
