package it.univ.smarttraffic.dominio.rete;

import it.univ.smarttraffic.dominio.comune.Coordinate;
import it.univ.smarttraffic.dominio.comune.Geometria;
import it.univ.smarttraffic.dominio.comune.IdOsm;
import it.univ.smarttraffic.dominio.comune.TransizioneNonConsentitaException;
import it.univ.smarttraffic.dominio.evento.EventoDominio;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrattoStradaleTest {

    private static final Geometria GEOMETRIA =
            new Geometria(List.of(new Coordinate(43.0, 13.0), new Coordinate(43.1, 13.1)));

    private static TrattoStradale nuovo() {
        return new TrattoStradale(1, "  Via Roma ", IdOsm.way(9_000_001), GEOMETRIA, 50);
    }

    @Test
    void nasceRegolareApertoESenzaEventi() {
        TrattoStradale t = nuovo();
        assertEquals(StatoTratto.REGOLARE, t.getStato());
        assertFalse(t.isChiusoManualmente());
        assertEquals("Via Roma", t.getNome());
        assertTrue(t.prelevaEventi().isEmpty());
    }

    @Test
    void creazioneRifiutaDatiNonValidi() {
        assertThrows(IllegalArgumentException.class, () -> new TrattoStradale(1, " ", IdOsm.way(1), GEOMETRIA, 50));
        assertThrows(IllegalArgumentException.class, () -> new TrattoStradale(1, "x", IdOsm.way(1), GEOMETRIA, 0));
        assertThrows(IllegalArgumentException.class, () -> new TrattoStradale(1, "x", IdOsm.way(1), GEOMETRIA, -10));
        assertThrows(NullPointerException.class, () -> new TrattoStradale(1, null, IdOsm.way(1), GEOMETRIA, 50));
        assertThrows(NullPointerException.class, () -> new TrattoStradale(1, "x", null, GEOMETRIA, 50));
        assertThrows(NullPointerException.class, () -> new TrattoStradale(1, "x", IdOsm.way(1), null, 50));
    }


    @Test
    void ilMonitoraggioCambiaLoStatoEdEmetteUnEvento() {
        TrattoStradale t = nuovo();
        assertTrue(t.aggiornaStatoDaMonitoraggio(StatoTratto.CONGESTIONATO));
        assertEquals(StatoTratto.CONGESTIONATO, t.getStato());

        List<EventoDominio> eventi = t.prelevaEventi();
        assertEquals(1, eventi.size());
        StatoTrattoCambiato e = assertInstanceOf(StatoTrattoCambiato.class, eventi.get(0));
        assertEquals(1, e.idTratto());
        assertEquals(StatoTratto.REGOLARE, e.statoPrecedente());
        assertEquals(StatoTratto.CONGESTIONATO, e.nuovoStato());
    }

    @Test
    void unaLetturaUgualeAlloStatoCorrenteNonEmetteNulla() {
        TrattoStradale t = nuovo();
        assertFalse(t.aggiornaStatoDaMonitoraggio(StatoTratto.REGOLARE));
        assertTrue(t.prelevaEventi().isEmpty());
    }

    @Test
    void ilMonitoraggioNonPuoImporreLaChiusura() {
        TrattoStradale t = nuovo();
        assertThrows(TransizioneNonConsentitaException.class,
                () -> t.aggiornaStatoDaMonitoraggio(StatoTratto.CHIUSO));
        assertEquals(StatoTratto.REGOLARE, t.getStato());
        assertThrows(NullPointerException.class, () -> t.aggiornaStatoDaMonitoraggio(null));
    }


    @Test
    void laChiusuraManualePrevaleSulMonitoraggio() {
        TrattoStradale t = nuovo();
        t.chiudiManualmente();
        assertEquals(StatoTratto.CHIUSO, t.getStato());
        assertTrue(t.isChiusoManualmente());
        t.prelevaEventi();

        assertFalse(t.aggiornaStatoDaMonitoraggio(StatoTratto.CONGESTIONATO));
        assertEquals(StatoTratto.CHIUSO, t.getStato());
        assertTrue(t.prelevaEventi().isEmpty());
    }

    @Test
    void nonSiChiudeDueVolte() {
        TrattoStradale t = nuovo();
        t.chiudiManualmente();
        assertThrows(TransizioneNonConsentitaException.class, t::chiudiManualmente);
    }

    @Test
    void riaprireRiportaARegolareEdEmetteUnEvento() {
        TrattoStradale t = nuovo();
        t.aggiornaStatoDaMonitoraggio(StatoTratto.RALLENTATO);
        t.chiudiManualmente();
        t.prelevaEventi();

        t.riapri();
        assertEquals(StatoTratto.REGOLARE, t.getStato());
        assertFalse(t.isChiusoManualmente());
        StatoTrattoCambiato e = assertInstanceOf(StatoTrattoCambiato.class, t.prelevaEventi().get(0));
        assertEquals(StatoTratto.CHIUSO, e.statoPrecedente());
        assertEquals(StatoTratto.REGOLARE, e.nuovoStato());
        assertTrue(t.aggiornaStatoDaMonitoraggio(StatoTratto.CONGESTIONATO));
    }

    @Test
    void nonSiRiapreUnTrattoNonChiusoManualmente() {
        TrattoStradale t = nuovo();
        assertThrows(TransizioneNonConsentitaException.class, t::riapri);
        t.aggiornaStatoDaMonitoraggio(StatoTratto.CONGESTIONATO);
        assertThrows(TransizioneNonConsentitaException.class, t::riapri);
    }

    @Test
    void soloLaChiusuraNonEDeterminabileDaiSensori() {
        assertTrue(StatoTratto.REGOLARE.isDeterminabileDaSensori());
        assertTrue(StatoTratto.RALLENTATO.isDeterminabileDaSensori());
        assertTrue(StatoTratto.CONGESTIONATO.isDeterminabileDaSensori());
        assertFalse(StatoTratto.CHIUSO.isDeterminabileDaSensori());
    }

    @Test
    void lEventoDiCambiamentoRichiedeDueStatiDiversi() {
        assertThrows(IllegalArgumentException.class,
                () -> new StatoTrattoCambiato(1, StatoTratto.REGOLARE, StatoTratto.REGOLARE));
        assertThrows(NullPointerException.class,
                () -> new StatoTrattoCambiato(1, null, StatoTratto.REGOLARE));
    }
}
