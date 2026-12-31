package it.univ.smarttraffic.infrastruttura.osm;

import it.univ.smarttraffic.dominio.comune.Coordinate;
import it.univ.smarttraffic.dominio.comune.Geometria;
import it.univ.smarttraffic.dominio.comune.IdOsm;
import it.univ.smarttraffic.dominio.comune.TipoElementoOsm;
import it.univ.smarttraffic.porte.servizi.DatiTrattoOsm;
import it.univ.smarttraffic.porte.servizi.ServizioMappe;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class ServizioMappeOsmSimulato implements ServizioMappe {

    static final int LIMITE_PREDEFINITO_KMH = TagOsm.LIMITE_PREDEFINITO_KMH;

    private final Map<IdOsm, ElementoOsm> elementi = new ConcurrentHashMap<>();

    private record ElementoOsm(Map<String, String> tag, List<Coordinate> nodi) {
    }

    public ServizioMappeOsmSimulato aggiungiWay(long idWay, Map<String, String> tag, List<Coordinate> nodi) {
        elementi.put(IdOsm.way(idWay), new ElementoOsm(Map.copyOf(tag), List.copyOf(nodi)));
        return this;
    }

    public static ServizioMappeOsmSimulato conDatiDiEsempio() {
        return new ServizioMappeOsmSimulato()
                .aggiungiWay(9_000_001L, Map.of("name", "Via Roma", "maxspeed", "50"),
                        List.of(new Coordinate(43.1400, 13.0700), new Coordinate(43.1410, 13.0710),
                                new Coordinate(43.1420, 13.0725)))
                .aggiungiWay(9_000_002L, Map.of("name", "Corso Garibaldi", "maxspeed", "30"),
                        List.of(new Coordinate(43.1430, 13.0740), new Coordinate(43.1440, 13.0755)))
                .aggiungiWay(9_000_003L, Map.of("name", "Viale della Libertà", "maxspeed", "70 km/h"),
                        List.of(new Coordinate(43.1450, 13.0770), new Coordinate(43.1470, 13.0800),
                                new Coordinate(43.1490, 13.0840)))
                .aggiungiWay(9_000_004L, Map.of("highway", "residential"),
                        List.of(new Coordinate(43.1380, 13.0680), new Coordinate(43.1385, 13.0690)));
    }

    @Override
    public Optional<DatiTrattoOsm> recuperaTratto(IdOsm idOsm) {
        Objects.requireNonNull(idOsm, "L'id OSM è obbligatorio");
        if (idOsm.tipo() != TipoElementoOsm.WAY) {
            return Optional.empty();
        }
        ElementoOsm elemento = elementi.get(idOsm);
        if (elemento == null || elemento.nodi().size() < 2) {
            return Optional.empty();
        }
        return Optional.of(new DatiTrattoOsm(
                TagOsm.nome(idOsm, elemento.tag()),
                new Geometria(elemento.nodi()),
                TagOsm.limiteVelocita(elemento.tag())));
    }
}
