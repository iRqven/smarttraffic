package it.univ.smarttraffic.porte.repository;

import it.univ.smarttraffic.dominio.intervento.stato.Assegnato;
import it.univ.smarttraffic.dominio.intervento.stato.Completato;
import it.univ.smarttraffic.dominio.intervento.stato.InCorso;
import it.univ.smarttraffic.dominio.intervento.stato.Programmato;
import it.univ.smarttraffic.dominio.intervento.stato.RapportoFinale;
import it.univ.smarttraffic.dominio.segnalazione.stato.InVerifica;
import it.univ.smarttraffic.dominio.segnalazione.stato.Inviata;
import it.univ.smarttraffic.dominio.segnalazione.stato.Respinta;
import it.univ.smarttraffic.dominio.segnalazione.stato.Risolta;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaginaTest {

    @Test
    void laRichiestaRifiutaValoriFuoriIntervallo() {
        assertThrows(IllegalArgumentException.class, () -> new RichiestaPagina(-1, 20));
        assertThrows(IllegalArgumentException.class, () -> new RichiestaPagina(0, 0));
        assertThrows(IllegalArgumentException.class, () -> new RichiestaPagina(0, RichiestaPagina.DIMENSIONE_MASSIMA + 1));
        assertEquals(RichiestaPagina.DIMENSIONE_MASSIMA, new RichiestaPagina(0, RichiestaPagina.DIMENSIONE_MASSIMA).dimensione());
    }

    @Test
    void estraeLaPaginaRichiestaEIlTotale() {
        List<Integer> tutti = List.of(1, 2, 3, 4, 5);
        Pagina<Integer> seconda = Pagina.estraiDa(tutti, new RichiestaPagina(1, 2));
        assertEquals(List.of(3, 4), seconda.elementi());
        assertEquals(5, seconda.totaleElementi());
        assertEquals(3, seconda.totalePagine());
        assertEquals(List.of(5), Pagina.estraiDa(tutti, new RichiestaPagina(2, 2)).elementi());
    }

    @Test
    void unaPaginaOltreLaFineEVuotaMaConservaIlTotale() {
        Pagina<Integer> fuori = Pagina.estraiDa(List.of(1, 2, 3), new RichiestaPagina(9, 2));
        assertTrue(fuori.elementi().isEmpty());
        assertEquals(3, fuori.totaleElementi());
        assertEquals(0, Pagina.estraiDa(List.<Integer>of(), new RichiestaPagina(0, 5)).totalePagine());
    }

    @Test
    void mappaConservaLaStruttura() {
        Pagina<String> p = Pagina.estraiDa(List.of(1, 2, 3), new RichiestaPagina(0, 2)).mappa(n -> "n" + n);
        assertEquals(List.of("n1", "n2"), p.elementi());
        assertEquals(3, p.totaleElementi());
    }

    @Test
    void ogniStatoDiDominioHaUnCodiceStabile() {
        assertEquals(FiltroSegnalazioni.Stato.INVIATA, FiltroSegnalazioni.Stato.di(new Inviata()));
        assertEquals(FiltroSegnalazioni.Stato.IN_VERIFICA, FiltroSegnalazioni.Stato.di(new InVerifica()));
        assertEquals(FiltroSegnalazioni.Stato.RISOLTA, FiltroSegnalazioni.Stato.di(new Risolta()));
        assertEquals(FiltroSegnalazioni.Stato.RESPINTA, FiltroSegnalazioni.Stato.di(new Respinta("motivo")));
        assertEquals(FiltroInterventi.Stato.PROGRAMMATO, FiltroInterventi.Stato.di(new Programmato()));
        assertEquals(FiltroInterventi.Stato.ASSEGNATO, FiltroInterventi.Stato.di(new Assegnato(7)));
        assertEquals(FiltroInterventi.Stato.IN_CORSO, FiltroInterventi.Stato.di(new InCorso(7)));
        assertEquals(FiltroInterventi.Stato.COMPLETATO,
                FiltroInterventi.Stato.di(new Completato(7, new RapportoFinale("fatto", "nessuna"))));
    }
}
