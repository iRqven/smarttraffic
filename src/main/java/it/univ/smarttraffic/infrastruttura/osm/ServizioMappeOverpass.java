package it.univ.smarttraffic.infrastruttura.osm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.univ.smarttraffic.dominio.comune.Coordinate;
import it.univ.smarttraffic.dominio.comune.Geometria;
import it.univ.smarttraffic.dominio.comune.IdOsm;
import it.univ.smarttraffic.dominio.comune.TipoElementoOsm;
import it.univ.smarttraffic.porte.servizi.DatiTrattoOsm;
import it.univ.smarttraffic.porte.servizi.ServizioMappe;
import it.univ.smarttraffic.porte.servizi.ServizioMappeNonDisponibileException;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

// Dati © contributori OpenStreetMap (ODbL)
public final class ServizioMappeOverpass implements ServizioMappe {

    public static final String URL_PREDEFINITO = "https://overpass-api.de/api/interpreter";

    private final HttpClient client;
    private final URI endpoint;
    private final Duration timeoutRichiesta;
    private final ObjectMapper json = new ObjectMapper();

    public ServizioMappeOverpass(URI endpoint, Duration timeoutRichiesta) {
        this(HttpClient.newBuilder().connectTimeout(timeoutRichiesta).build(), endpoint, timeoutRichiesta);
    }

    ServizioMappeOverpass(HttpClient client, URI endpoint, Duration timeoutRichiesta) {
        this.client = Objects.requireNonNull(client);
        this.endpoint = Objects.requireNonNull(endpoint);
        this.timeoutRichiesta = Objects.requireNonNull(timeoutRichiesta);
    }

    @Override
    public Optional<DatiTrattoOsm> recuperaTratto(IdOsm idOsm) {
        Objects.requireNonNull(idOsm, "L'id OSM è obbligatorio");
        if (idOsm.tipo() != TipoElementoOsm.WAY) {
            return Optional.empty();
        }
        JsonNode radice = interroga(idOsm);
        JsonNode elementi = radice.path("elements");
        if (!elementi.isArray() || elementi.isEmpty()) {
            return Optional.empty();
        }
        JsonNode way = elementi.get(0);
        List<Coordinate> vertici = vertici(way.path("geometry"));
        if (vertici.size() < 2) {
            return Optional.empty();
        }
        Map<String, String> tag = new HashMap<>();
        way.path("tags").fields().forEachRemaining(e -> tag.put(e.getKey(), e.getValue().asText()));
        return Optional.of(new DatiTrattoOsm(
                TagOsm.nome(idOsm, tag), new Geometria(vertici), TagOsm.limiteVelocita(tag)));
    }

    private JsonNode interroga(IdOsm idOsm) {
        String query = "[out:json][timeout:25];way(" + idOsm.valore() + ");out geom;";
        HttpRequest richiesta = HttpRequest.newBuilder(endpoint)
                .timeout(timeoutRichiesta)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Accept", "application/json")
                .header("User-Agent", "SmartTraffic-UniversityProject/1.0")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "data=" + URLEncoder.encode(query, StandardCharsets.UTF_8)))
                .build();
        try {
            HttpResponse<String> risposta = client.send(richiesta, HttpResponse.BodyHandlers.ofString());
            if (risposta.statusCode() != 200) {
                throw new ServizioMappeNonDisponibileException(
                        "OpenStreetMap (Overpass) ha risposto con HTTP " + risposta.statusCode());
            }
            return json.readTree(risposta.body());
        } catch (IOException e) {
            throw new ServizioMappeNonDisponibileException(
                    "OpenStreetMap (Overpass) non raggiungibile o risposta illeggibile", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServizioMappeNonDisponibileException("Richiesta a OpenStreetMap interrotta", e);
        }
    }

    private static List<Coordinate> vertici(JsonNode geometria) {
        List<Coordinate> punti = new ArrayList<>();
        if (geometria.isArray()) {
            for (JsonNode p : geometria) {
                // i nodi non scaricati (fuori area) arrivano come null: si saltano
                if (p.hasNonNull("lat") && p.hasNonNull("lon")) {
                    punti.add(new Coordinate(p.get("lat").asDouble(), p.get("lon").asDouble()));
                }
            }
        }
        return punti;
    }
}
