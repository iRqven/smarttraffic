package it.univ.smarttraffic.dominio.segnalazione.stato;

public record Inviata() implements StatoSegnalazione {

    @Override
    public String nome() {
        return "Inviata";
    }

    @Override
    public StatoSegnalazione prendiInCarico() {
        return new InVerifica();
    }
}
