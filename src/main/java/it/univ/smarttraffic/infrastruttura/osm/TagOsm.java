package it.univ.smarttraffic.infrastruttura.osm;

import it.univ.smarttraffic.dominio.comune.IdOsm;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class TagOsm {

    static final int LIMITE_PREDEFINITO_KMH = 50;

    private static final Pattern MAXSPEED = Pattern.compile("^(\\d{1,3})(\\s*km/h)?$");

    private TagOsm() {
    }

    static String nome(IdOsm idOsm, Map<String, String> tag) {
        String nome = tag.get("name");
        return nome == null || nome.isBlank() ? idOsm.toString() : nome;
    }

    static int limiteVelocita(Map<String, String> tag) {
        String valore = tag.get("maxspeed");
        if (valore == null) {
            return LIMITE_PREDEFINITO_KMH;
        }
        Matcher m = MAXSPEED.matcher(valore.strip());
        if (m.matches()) {
            int limite = Integer.parseInt(m.group(1));
            if (limite > 0) {
                return limite;
            }
        }
        return LIMITE_PREDEFINITO_KMH;
    }
}
