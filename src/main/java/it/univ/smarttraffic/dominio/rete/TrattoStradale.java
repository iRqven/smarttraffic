package it.univ.smarttraffic.dominio.rete;

import it.univ.smarttraffic.dominio.comune.Geometria;
import it.univ.smarttraffic.dominio.comune.IdOsm;
import it.univ.smarttraffic.dominio.comune.TransizioneNonConsentitaException;
import it.univ.smarttraffic.dominio.evento.EventoDominio;
import it.univ.smarttraffic.dominio.evento.ProduceEventi;
import it.univ.smarttraffic.dominio.evento.RegistroEventi;

import java.util.List;
import java.util.Objects;

// Finché il tratto è chiuso manualmente, le letture dei sensori vengono ignorate
public class TrattoStradale implements ProduceEventi {

    private final long id;
    private final String nome;
    private final IdOsm idOsm;
    private final Geometria geometria;
    private final int limiteVelocitaKmh;
    private final RegistroEventi eventi = new RegistroEventi();

    private StatoTratto stato;
    private boolean chiusuraManuale;

    public TrattoStradale(long id, String nome, IdOsm idOsm, Geometria geometria, int limiteVelocitaKmh) {
        Objects.requireNonNull(nome, "Il nome è obbligatorio");
        if (nome.isBlank()) {
            throw new IllegalArgumentException("Il nome del tratto non può essere vuoto");
        }
        if (limiteVelocitaKmh <= 0) {
            throw new IllegalArgumentException(
                    "Il limite di velocità deve essere positivo: " + limiteVelocitaKmh);
        }
        this.id = id;
        this.nome = nome.strip();
        this.idOsm = Objects.requireNonNull(idOsm, "L'id OSM è obbligatorio");
        this.geometria = Objects.requireNonNull(geometria, "La geometria è obbligatoria");
        this.limiteVelocitaKmh = limiteVelocitaKmh;
        this.stato = StatoTratto.REGOLARE;
        this.chiusuraManuale = false;
    }


    public boolean aggiornaStatoDaMonitoraggio(StatoTratto nuovoStato) {
        Objects.requireNonNull(nuovoStato, "Il nuovo stato è obbligatorio");
        if (!nuovoStato.isDeterminabileDaSensori()) {
            throw new TransizioneNonConsentitaException(
                    "Lo stato '" + nuovoStato + "' non può essere impostato dal monitoraggio automatico");
        }
        if (chiusuraManuale || nuovoStato == stato) {
            return false;
        }
        cambiaStato(nuovoStato);
        return true;
    }

    public void chiudiManualmente() {
        if (chiusuraManuale) {
            throw new TransizioneNonConsentitaException(
                    "Il tratto '" + nome + "' è già chiuso manualmente");
        }
        chiusuraManuale = true;
        cambiaStato(StatoTratto.CHIUSO);
    }

    public void riapri() {
        if (!chiusuraManuale) {
            throw new TransizioneNonConsentitaException(
                    "Il tratto '" + nome + "' non è chiuso manualmente: nulla da riaprire");
        }
        chiusuraManuale = false;
        cambiaStato(StatoTratto.REGOLARE);
    }

    // Unico punto in cui lo stato viene modificato: garantisce che a ogni cambiamento corrisponda esattamente un evento
    private void cambiaStato(StatoTratto nuovoStato) {
        StatoTratto precedente = stato;
        stato = nuovoStato;
        eventi.registra(new StatoTrattoCambiato(id, precedente, nuovoStato));
    }

    @Override
    public List<EventoDominio> prelevaEventi() {
        return eventi.preleva();
    }


    public long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public IdOsm getIdOsm() {
        return idOsm;
    }

    public Geometria getGeometria() {
        return geometria;
    }

    public int getLimiteVelocitaKmh() {
        return limiteVelocitaKmh;
    }

    public StatoTratto getStato() {
        return stato;
    }

    public boolean isChiusoManualmente() {
        return chiusuraManuale;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TrattoStradale altro)) {
            return false;
        }
        return id == altro.id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }

    @Override
    public String toString() {
        return "TrattoStradale[id=" + id + ", nome=" + nome + ", osm=" + idOsm + ", stato=" + stato + "]";
    }
}
