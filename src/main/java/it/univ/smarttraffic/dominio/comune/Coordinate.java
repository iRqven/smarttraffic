package it.univ.smarttraffic.dominio.comune;

import java.util.Objects;

public record Coordinate(double latitudine, double longitudine) {

    private static final double RAGGIO_TERRESTRE_METRI = 6_371_000.0;

    public Coordinate {
        if (Double.isNaN(latitudine) || latitudine < -90.0 || latitudine > 90.0) {
            throw new IllegalArgumentException(
                    "Latitudine non valida (attesa in [-90, 90]): " + latitudine);
        }
        if (Double.isNaN(longitudine) || longitudine < -180.0 || longitudine > 180.0) {
            throw new IllegalArgumentException(
                    "Longitudine non valida (attesa in [-180, 180]): " + longitudine);
        }
    }

    public double distanzaMetri(Coordinate altra) {
        Objects.requireNonNull(altra, "La coordinata di arrivo è obbligatoria");

        double phi1 = Math.toRadians(latitudine);
        double phi2 = Math.toRadians(altra.latitudine);
        double deltaPhi = Math.toRadians(altra.latitudine - latitudine);
        double deltaLambda = Math.toRadians(altra.longitudine - longitudine);

        double sinPhi = Math.sin(deltaPhi / 2);
        double sinLambda = Math.sin(deltaLambda / 2);
        double a = sinPhi * sinPhi + Math.cos(phi1) * Math.cos(phi2) * sinLambda * sinLambda;

        // min(1, ...) protegge da piccoli errori di arrotondamento in virgola mobile
        return 2 * RAGGIO_TERRESTRE_METRI * Math.asin(Math.min(1.0, Math.sqrt(a)));
    }
}
