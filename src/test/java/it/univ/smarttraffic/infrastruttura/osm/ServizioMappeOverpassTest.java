package it.univ.smarttraffic.infrastruttura.osm;

import com.sun.net.httpserver.HttpServer;
import it.univ.smarttraffic.dominio.comune.IdOsm;
import it.univ.smarttraffic.dominio.comune.TipoElementoOsm;
import it.univ.smarttraffic.porte.servizi.DatiTrattoOsm;
import it.univ.smarttraffic.porte.servizi.ServizioMappeNonDisponibileException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ServizioMappeOverpassTest {

    private HttpServer server;
    private final AtomicReference<String> corpoRicevuto = new AtomicReference<>();
    private final AtomicReference<String> userAgent = new AtomicReference<>();
    private volatile int stato = 200;
    private volatile String risposta = "{}";

    @BeforeEach
    void avviaServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/interpreter", scambio -> {
            corpoRicevuto.set(new String(scambio.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            userAgent.set(scambio.getRequestHeaders().getFirst("User-Agent"));
            byte[] byteRisposta = risposta.getBytes(StandardCharsets.UTF_8);
            scambio.sendResponseHeaders(stato, byteRisposta.length);
            scambio.getResponseBody().write(byteRisposta);
            scambio.close();
        });
        server.start();
    }

    @AfterEach
    void fermaServer() {
        server.stop(0);
    }

    private ServizioMappeOverpass adapter() {
        return new ServizioMappeOverpass(
                URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/api/interpreter"),
                Duration.ofSeconds(5));
    }

    @Test
    void traduceUnaWayDiOpenStreetMapNelModelloDiDominio() {
        risposta = """
                {"elements":[{"type":"way","id":105883134,
                  "tags":{"highway":"residential","name":"Via Anfiteatro romano","maxspeed":"30"},
                  "geometry":[{"lat":43.1013749,"lon":13.49534},{"lat":43.1010278,"lon":13.496485},
                              {"lat":43.1000611,"lon":13.497474}]}]}""";

        Optional<DatiTrattoOsm> dati = adapter().recuperaTratto(IdOsm.way(105883134));

        assertThat(dati).isPresent();
        assertThat(dati.get().nome()).isEqualTo("Via Anfiteatro romano");
        assertThat(dati.get().limiteVelocitaKmh()).isEqualTo(30);
        assertThat(dati.get().geometria().punti()).hasSize(3);
        assertThat(dati.get().geometria().inizio().latitudine()).isEqualTo(43.1013749);
        assertThat(dati.get().geometria().inizio().longitudine()).isEqualTo(13.49534);
    }

    @Test
    void inviaLaQueryOverpassCorrettaEUnUserAgent() {
        risposta = "{\"elements\":[]}";
        adapter().recuperaTratto(IdOsm.way(105883134));

        String corpo = URLDecoder.decode(corpoRicevuto.get(), StandardCharsets.UTF_8);
        assertThat(corpo).isEqualTo("data=[out:json][timeout:25];way(105883134);out geom;");
        assertThat(userAgent.get()).contains("SmartTraffic");
    }

    @Test
    void senzaNomeNeLimiteValgonoGliStessiRipieghiDelSimulato() {
        risposta = """
                {"elements":[{"type":"way","id":7,"tags":{"highway":"residential","maxspeed":"IT:urban"},
                  "geometry":[{"lat":43.1,"lon":13.4},{"lat":43.2,"lon":13.5}]}]}""";

        DatiTrattoOsm dati = adapter().recuperaTratto(IdOsm.way(7)).orElseThrow();

        assertThat(dati.nome()).isEqualTo("way/7");
        assertThat(dati.limiteVelocitaKmh()).isEqualTo(TagOsm.LIMITE_PREDEFINITO_KMH);
    }

    @Test
    void unElementoInesistenteONonUtilizzabileEVuoto() {
        risposta = "{\"elements\":[]}";
        assertThat(adapter().recuperaTratto(IdOsm.way(1))).isEmpty();

        risposta = "{\"elements\":[{\"type\":\"way\",\"id\":1,\"tags\":{},\"geometry\":[{\"lat\":43.1,\"lon\":13.4}]}]}";
        assertThat(adapter().recuperaTratto(IdOsm.way(1))).isEmpty();

        risposta = "{\"elements\":[{\"type\":\"way\",\"id\":1,\"tags\":{}}]}";
        assertThat(adapter().recuperaTratto(IdOsm.way(1))).isEmpty();
    }

    @Test
    void soloLeWaySonoImportabiliENonSiChiamaLaReteAltrimenti() {
        corpoRicevuto.set(null);
        assertThat(adapter().recuperaTratto(new IdOsm(TipoElementoOsm.NODE, 5))).isEmpty();
        assertThat(corpoRicevuto.get()).isNull();
    }

    @Test
    void unErroreHttpDiOverpassEServizioNonDisponibile_nonUnNonTrovato() {
        stato = 429;
        risposta = "Too Many Requests";
        assertThatThrownBy(() -> adapter().recuperaTratto(IdOsm.way(1)))
                .isInstanceOf(ServizioMappeNonDisponibileException.class)
                .hasMessageContaining("429");
    }

    @Test
    void unaRispostaIlleggibileEServizioNonDisponibile() {
        risposta = "<html>errore</html>";
        assertThatThrownBy(() -> adapter().recuperaTratto(IdOsm.way(1)))
                .isInstanceOf(ServizioMappeNonDisponibileException.class);
    }

    @Test
    void unServerNonRaggiungibileEServizioNonDisponibile() {
        server.stop(0);
        assertThatThrownBy(() -> adapter().recuperaTratto(IdOsm.way(1)))
                .isInstanceOf(ServizioMappeNonDisponibileException.class);
    }
}
