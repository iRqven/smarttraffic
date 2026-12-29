package it.univ.smarttraffic.applicazione.rete;

import it.univ.smarttraffic.applicazione.comune.ConflittoException;
import it.univ.smarttraffic.applicazione.comune.EntitaNonTrovataException;
import it.univ.smarttraffic.applicazione.eventi.DiffusoreEventi;
import it.univ.smarttraffic.applicazione.sicurezza.Azione;
import it.univ.smarttraffic.applicazione.sicurezza.ControlloAccessi;
import it.univ.smarttraffic.dominio.comune.IdOsm;
import it.univ.smarttraffic.dominio.comune.TipoElementoOsm;
import it.univ.smarttraffic.dominio.rete.StatoTratto;
import it.univ.smarttraffic.dominio.rete.TrattoStradale;
import it.univ.smarttraffic.dominio.rete.classificazione.ClassificatoreStatoTratto;
import it.univ.smarttraffic.dominio.traffico.Misurazione;
import it.univ.smarttraffic.dominio.utente.Utente;
import it.univ.smarttraffic.porte.repository.TrattoStradaleRepository;
import it.univ.smarttraffic.porte.servizi.DatiTrattoOsm;
import it.univ.smarttraffic.porte.servizi.ServizioMappe;
import it.univ.smarttraffic.porte.servizi.ServizioMonitoraggioTraffico;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReteStradaleService {

    private final TrattoStradaleRepository tratti;
    private final ServizioMappe mappe;
    private final ServizioMonitoraggioTraffico monitoraggio;
    private final ClassificatoreStatoTratto classificatore;
    private final ControlloAccessi accessi;
    private final DiffusoreEventi eventi;

    public ReteStradaleService(TrattoStradaleRepository tratti, ServizioMappe mappe,
                               ServizioMonitoraggioTraffico monitoraggio,
                               ClassificatoreStatoTratto classificatore,
                               ControlloAccessi accessi, DiffusoreEventi eventi) {
        this.tratti = Objects.requireNonNull(tratti);
        this.mappe = Objects.requireNonNull(mappe);
        this.monitoraggio = Objects.requireNonNull(monitoraggio);
        this.classificatore = Objects.requireNonNull(classificatore);
        this.accessi = Objects.requireNonNull(accessi);
        this.eventi = Objects.requireNonNull(eventi);
    }


    public TrattoStradale importaTratto(Utente attore, IdOsm idOsm) {
        accessi.verifica(attore, Azione.IMPORTARE_TRATTO);
        Objects.requireNonNull(idOsm, "L'id OSM è obbligatorio");
        if (idOsm.tipo() != TipoElementoOsm.WAY) {
            throw new IllegalArgumentException(
                    "Un tratto stradale corrisponde a una way OSM, ricevuto: " + idOsm);
        }
        if (tratti.trovaPerIdOsm(idOsm).isPresent()) {
            throw new ConflittoException("Il tratto " + idOsm + " è già presente nella rete");
        }
        DatiTrattoOsm dati = mappe.recuperaTratto(idOsm)
                .orElseThrow(() -> new EntitaNonTrovataException("Elemento OSM", idOsm));

        TrattoStradale tratto = new TrattoStradale(
                tratti.prossimoId(), dati.nome(), idOsm, dati.geometria(), dati.limiteVelocitaKmh());

        tratti.salva(tratto);
        return tratto;
    }

    public TrattoStradale chiudiTratto(Utente attore, long idTratto) {
        accessi.verifica(attore, Azione.CHIUDERE_TRATTO);
        TrattoStradale tratto = caricaTratto(idTratto);

        tratto.chiudiManualmente();

        tratti.salva(tratto);
        eventi.diffondi(tratto);
        return tratto;
    }

    public TrattoStradale riapriTratto(Utente attore, long idTratto) {
        accessi.verifica(attore, Azione.RIAPRIRE_TRATTO);
        TrattoStradale tratto = caricaTratto(idTratto);

        tratto.riapri();

        tratti.salva(tratto);
        eventi.diffondi(tratto);
        return tratto;
    }


    public boolean aggiornaStatoDaMonitoraggio(long idTratto) {
        return aggiorna(caricaTratto(idTratto));
    }

    public int aggiornaStatiDaMonitoraggio() {
        int cambiati = 0;
        for (TrattoStradale tratto : tratti.trovaTutti()) {
            if (aggiorna(tratto)) {
                cambiati++;
            }
        }
        return cambiati;
    }

    public EsitoLettura registraLettura(long idTratto, Misurazione misurazione) {
        Objects.requireNonNull(misurazione, "La misurazione è obbligatoria");
        TrattoStradale tratto = caricaTratto(idTratto);
        boolean cambiato = applica(tratto, misurazione);
        return new EsitoLettura(tratto, cambiato);
    }

    private boolean aggiorna(TrattoStradale tratto) {
        if (tratto.isChiusoManualmente()) {
            return false;
        }
        Optional<Misurazione> misurazione = monitoraggio.ultimaMisurazione(tratto.getIdOsm());
        return misurazione.isPresent() && applica(tratto, misurazione.get());
    }

    private boolean applica(TrattoStradale tratto, Misurazione misurazione) {
        if (tratto.isChiusoManualmente()) {
            return false;
        }
        StatoTratto nuovoStato = classificatore.classifica(misurazione, tratto.getLimiteVelocitaKmh());

        boolean cambiato = tratto.aggiornaStatoDaMonitoraggio(nuovoStato);
        if (cambiato) {
            tratti.salva(tratto);
            eventi.diffondi(tratto);
        }
        return cambiato;
    }


    @Transactional(readOnly = true)
    public List<TrattoStradale> elencaTratti() {
        return tratti.trovaTutti();
    }

    // Elenca i tratti, opzionalmente solo quelli nello stato indicato (null = tutti)
    @Transactional(readOnly = true)
    public List<TrattoStradale> elencaTratti(StatoTratto stato) {
        return tratti.trovaTutti().stream()
                .filter(t -> stato == null || t.getStato() == stato)
                .toList();
    }

    @Transactional(readOnly = true)
    public TrattoStradale trovaTratto(long idTratto) {
        return caricaTratto(idTratto);
    }

    private TrattoStradale caricaTratto(long id) {
        return tratti.trovaPerId(id)
                .orElseThrow(() -> new EntitaNonTrovataException("Tratto stradale", id));
    }
}
