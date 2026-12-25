package it.univ.smarttraffic.dominio.segnalazione.stato;

public record InVerifica() implements StatoSegnalazione {

    @Override
    public String nome() {
        return "In verifica";
    }

    @Override
    public boolean consenteCollegamentoIntervento() {
        return true;
    }

    @Override
    public StatoSegnalazione risolvi() {
        return new Risolta();
    }

    @Override
    public StatoSegnalazione respingi(String motivazione) {
        return new Respinta(motivazione);
    }
}
