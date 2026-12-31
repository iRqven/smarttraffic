package it.univ.smarttraffic.infrastruttura.sicurezza;

import it.univ.smarttraffic.dominio.comune.Email;
import it.univ.smarttraffic.dominio.utente.Ruolo;
import it.univ.smarttraffic.dominio.utente.Utente;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmettitoreTokenJwtTest {

    private static final String SEGRETO = "segreto-di-prova-lungo-almeno-32-caratteri";
    private static final Utente ANNA = new Utente(5, "Anna", new Email("anna@example.org"), Ruolo.CITTADINO);

    private static Clock alle(Instant istante) {
        return Clock.fixed(istante, ZoneOffset.UTC);
    }

    @Test
    void ilTokenEmessoSiVerificaERestituisceLIdDellUtente() {
        EmettitoreTokenJwt emettitore = new EmettitoreTokenJwt(SEGRETO, 60, Clock.systemUTC());
        String token = emettitore.emetti(ANNA);
        assertEquals(3, token.split("\\.").length, "header.payload.firma");
        assertEquals(Optional.of(5L), emettitore.idUtenteDa(token));
    }

    @Test
    void unTokenScadutoNonVieneAccettato() {
        Instant dueOreFa = Instant.now().minus(Duration.ofHours(2));
        String vecchio = new EmettitoreTokenJwt(SEGRETO, 60, alle(dueOreFa)).emetti(ANNA);
        assertEquals(Optional.empty(), new EmettitoreTokenJwt(SEGRETO, 60, Clock.systemUTC()).idUtenteDa(vecchio));
    }

    @Test
    void firmaDiUnAltroSegretoOTokenMalformatoVengonoRifiutati() {
        EmettitoreTokenJwt emettitore = new EmettitoreTokenJwt(SEGRETO, 60, Clock.systemUTC());
        String altroSegreto = new EmettitoreTokenJwt("un-altro-segreto-lungo-almeno-32-caratteri", 60,
                Clock.systemUTC()).emetti(ANNA);
        assertEquals(Optional.empty(), emettitore.idUtenteDa(altroSegreto));
        assertEquals(Optional.empty(), emettitore.idUtenteDa("non-un-jwt"));
        assertEquals(Optional.empty(), emettitore.idUtenteDa(""));
        assertEquals(Optional.empty(), emettitore.idUtenteDa(null));
    }

    @Test
    void segretoTroppoCortoODurataNonValidaFermanoLAvvio() {
        assertThrows(IllegalStateException.class, () -> new EmettitoreTokenJwt("corto", 60, Clock.systemUTC()));
        assertThrows(IllegalStateException.class, () -> new EmettitoreTokenJwt("", 60, Clock.systemUTC()));
        assertThrows(IllegalStateException.class, () -> new EmettitoreTokenJwt(SEGRETO, 0, Clock.systemUTC()));
    }
}
