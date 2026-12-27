package it.univ.smarttraffic.porte.servizi;

public interface CodificatorePassword {

    String codifica(String passwordInChiaro);

    boolean corrisponde(String passwordInChiaro, String hash);
}
