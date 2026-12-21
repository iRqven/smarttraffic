package it.univ.smarttraffic.dominio.comune;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValueObjectComuniTest {


    @Test
    void coordinateValideSonoAccettateAgliEstremi() {
        new Coordinate(-90, -180);
        new Coordinate(90, 180);
        assertEquals(new Coordinate(43.1, 13.0), new Coordinate(43.1, 13.0));
    }

    @Test
    void coordinateFuoriIntervalloONanSonoRifiutate() {
        assertThrows(IllegalArgumentException.class, () -> new Coordinate(90.0001, 0));
        assertThrows(IllegalArgumentException.class, () -> new Coordinate(-90.0001, 0));
        assertThrows(IllegalArgumentException.class, () -> new Coordinate(0, 180.0001));
        assertThrows(IllegalArgumentException.class, () -> new Coordinate(0, -180.0001));
        assertThrows(IllegalArgumentException.class, () -> new Coordinate(Double.NaN, 0));
        assertThrows(IllegalArgumentException.class, () -> new Coordinate(0, Double.NaN));
    }

    @Test
    void distanzaHaversineEPlausibile() {
        Coordinate a = new Coordinate(0, 0);
        assertEquals(0.0, a.distanzaMetri(a), 1e-9);
        assertEquals(111_195.0, a.distanzaMetri(new Coordinate(0, 1)), 200.0);
        assertThrows(NullPointerException.class, () -> a.distanzaMetri(null));
    }


    @Test
    void emailENormalizzataInMinuscoloESenzaSpazi() {
        assertEquals("giulia.bianchi@example.org", new Email("  Giulia.Bianchi@Example.ORG ").indirizzo());
        assertEquals(new Email("a@b.it"), new Email("A@B.IT"));
    }

    @Test
    void emailMalformataONullaERifiutata() {
        for (String non : List.of("", "senza-chiocciola", "a@", "@b.it", "a@b", "a b@c.it")) {
            assertThrows(IllegalArgumentException.class, () -> new Email(non), non);
        }
        assertThrows(NullPointerException.class, () -> new Email(null));
    }


    @Test
    void idOsmRichiedeTipoEValorePositivo() {
        assertEquals("way/42", IdOsm.way(42).toString());
        assertEquals(new IdOsm(TipoElementoOsm.NODE, 7), new IdOsm(TipoElementoOsm.NODE, 7));
        assertNotEquals(new IdOsm(TipoElementoOsm.NODE, 7), IdOsm.way(7));
        assertThrows(IllegalArgumentException.class, () -> IdOsm.way(0));
        assertThrows(IllegalArgumentException.class, () -> IdOsm.way(-1));
        assertThrows(NullPointerException.class, () -> new IdOsm(null, 1));
    }


    @Test
    void geometriaRichiedeAlmenoDuePunti() {
        assertThrows(IllegalArgumentException.class, () -> new Geometria(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Geometria(List.of(new Coordinate(1, 1))));
        assertThrows(NullPointerException.class, () -> new Geometria(null));
    }

    @Test
    void geometriaFaUnaCopiaDifensivaImmutabile() {
        List<Coordinate> originale = new ArrayList<>(List.of(new Coordinate(1, 1), new Coordinate(2, 2)));
        Geometria g = new Geometria(originale);

        originale.add(new Coordinate(3, 3));
        assertEquals(2, g.punti().size());

        assertThrows(UnsupportedOperationException.class, () -> g.punti().add(new Coordinate(4, 4)));
    }

    @Test
    void geometriaRifiutaPuntiNull() {
        List<Coordinate> conNull = new ArrayList<>();
        conNull.add(new Coordinate(1, 1));
        conNull.add(null);
        assertThrows(NullPointerException.class, () -> new Geometria(conNull));
    }

    @Test
    void geometriaCalcolaInizioFineELunghezza() {
        Coordinate a = new Coordinate(0, 0);
        Coordinate b = new Coordinate(0, 1);
        Coordinate c = new Coordinate(0, 2);
        Geometria g = new Geometria(List.of(a, b, c));
        assertEquals(a, g.inizio());
        assertEquals(c, g.fine());
        assertEquals(a.distanzaMetri(b) + b.distanzaMetri(c), g.lunghezzaMetri(), 1e-6);
        assertTrue(g.lunghezzaMetri() > 200_000);
    }
}
