package it.univ.smarttraffic.dominio.evento;

@FunctionalInterface
public interface ListenerEventi<E extends EventoDominio> {

    void gestisci(E evento);
}
