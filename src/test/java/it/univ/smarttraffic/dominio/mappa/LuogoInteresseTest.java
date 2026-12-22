package it.univ.smarttraffic.dominio.mappa;

import it.univ.smarttraffic.dominio.comune.Coordinate;
import it.univ.smarttraffic.dominio.comune.IdOsm;
import it.univ.smarttraffic.dominio.comune.TipoElementoOsm;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LuogoInteresseTest {

    private static final Coordinate POSIZIONE = new Coordinate(43.1412, 13.0724);
    private static final IdOsm OSM = new IdOsm(TipoElementoOsm.NODE, 9_200_001);

    @Test
    void ilNomeVieneRipulitoDagliSpaziEsterni() {
        LuogoInteresse l = new LuogoInteresse(1, "  Ospedale  ", TipoLuogo.OSPEDALE, POSIZIONE, OSM);
        assertEquals("Ospedale", l.nome());
    }

    @Test
    void identificativoNonPositivoRifiutato() {
        assertThrows(IllegalArgumentException.class,
                () -> new LuogoInteresse(0, "Ospedale", TipoLuogo.OSPEDALE, POSIZIONE, OSM));
    }

    @Test
    void nomeVuotoORoppoLungoRifiutato() {
        assertThrows(IllegalArgumentException.class,
                () -> new LuogoInteresse(1, "   ", TipoLuogo.OSPEDALE, POSIZIONE, OSM));
        assertThrows(IllegalArgumentException.class,
                () -> new LuogoInteresse(1, "x".repeat(256), TipoLuogo.OSPEDALE, POSIZIONE, OSM));
    }

    @Test
    void campiObbligatoriNonNulli() {
        assertThrows(NullPointerException.class, () -> new LuogoInteresse(1, null, TipoLuogo.OSPEDALE, POSIZIONE, OSM));
        assertThrows(NullPointerException.class, () -> new LuogoInteresse(1, "A", null, POSIZIONE, OSM));
        assertThrows(NullPointerException.class, () -> new LuogoInteresse(1, "A", TipoLuogo.OSPEDALE, null, OSM));
        assertThrows(NullPointerException.class, () -> new LuogoInteresse(1, "A", TipoLuogo.OSPEDALE, POSIZIONE, null));
    }
}
