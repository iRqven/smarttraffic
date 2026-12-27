package it.univ.smarttraffic.porte.repository;

import it.univ.smarttraffic.dominio.mappa.LuogoInteresse;

import java.util.List;

public interface LuogoInteresseRepository {

    List<LuogoInteresse> trovaTutti();

    void salva(LuogoInteresse luogo);
}
