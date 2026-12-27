package it.univ.smarttraffic.porte.repository;

import it.univ.smarttraffic.dominio.segnalazione.stato.StatoSegnalazione;

import java.util.Locale;

// Un criterio null significa "nessun vincolo"
public record FiltroSegnalazioni(Stato stato, Long idTratto, Long idAutore) {

    // Codici stabili degli stati, usati nell'API e nella persistenza al posto delle etichette italiane di StatoSegnalazione#nome() (che contengono spazi e possono cambiare)
    public enum Stato {
        INVIATA, IN_VERIFICA, RISOLTA, RESPINTA;

        public static Stato di(StatoSegnalazione stato) {
            return valueOf(stato.nome().toUpperCase(Locale.ROOT).replace(' ', '_'));
        }

        public boolean corrisponde(StatoSegnalazione stato) {
            return this == di(stato);
        }
    }

    public static FiltroSegnalazioni nessuno() {
        return new FiltroSegnalazioni(null, null, null);
    }

    public FiltroSegnalazioni soloDi(long idAutoreVincolato) {
        return new FiltroSegnalazioni(stato, idTratto, idAutoreVincolato);
    }
}
