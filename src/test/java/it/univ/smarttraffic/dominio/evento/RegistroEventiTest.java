package it.univ.smarttraffic.dominio.evento;

import it.univ.smarttraffic.dominio.intervento.InterventoAssegnato;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistroEventiTest {

    private static final EventoDominio E1 = new InterventoAssegnato(1, 1, 1);
    private static final EventoDominio E2 = new InterventoAssegnato(2, 1, 1);

    @Test
    void ilRegistroConservaGliEventiInOrdineELiConsegnaUnaSolaVolta() {
        RegistroEventi registro = new RegistroEventi();
        registro.registra(E1);
        registro.registra(E2);
        assertEquals(List.of(E1, E2), registro.preleva());
        assertTrue(registro.preleva().isEmpty());
    }

    @Test
    void ilRegistroRifiutaEventiNull() {
        assertThrows(NullPointerException.class, () -> new RegistroEventi().registra(null));
    }

    @Test
    void laListaConsegnataEImmutabile() {
        RegistroEventi registro = new RegistroEventi();
        registro.registra(E1);
        List<EventoDominio> consegnati = registro.preleva();
        assertThrows(UnsupportedOperationException.class, () -> consegnati.add(E2));
    }

    @Test
    void pubblicaTuttiInoltraOgniEventoInOrdine() {
        List<EventoDominio> ricevuti = new ArrayList<>();
        PublisherEventi publisher = ricevuti::add;
        publisher.pubblicaTutti(List.of(E1, E2));
        assertEquals(List.of(E1, E2), ricevuti);
        assertThrows(NullPointerException.class, () -> publisher.pubblicaTutti(null));
    }

    @Test
    void ilListenerEUnaInterfacciaFunzionale() {
        List<EventoDominio> ricevuti = new ArrayList<>();
        ListenerEventi<EventoDominio> listener = ricevuti::add;
        listener.gestisci(E1);
        assertEquals(List.of(E1), ricevuti);
    }
}
