package it.univ.smarttraffic.dominio.rete;

public enum StatoTratto {

    REGOLARE(true),
    RALLENTATO(true),
    CONGESTIONATO(true),
    CHIUSO(false);

    private final boolean determinabileDaSensori;

    StatoTratto(boolean determinabileDaSensori) {
        this.determinabileDaSensori = determinabileDaSensori;
    }

    public boolean isDeterminabileDaSensori() {
        return determinabileDaSensori;
    }
}
