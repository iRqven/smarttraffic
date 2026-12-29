package it.univ.smarttraffic.applicazione.interventi;

import it.univ.smarttraffic.applicazione.comune.ConflittoException;
import it.univ.smarttraffic.applicazione.comune.EntitaNonTrovataException;
import it.univ.smarttraffic.applicazione.eventi.DiffusoreEventi;
import it.univ.smarttraffic.applicazione.sicurezza.AccessoNegatoException;
import it.univ.smarttraffic.applicazione.sicurezza.Azione;
import it.univ.smarttraffic.applicazione.sicurezza.ControlloAccessi;
import it.univ.smarttraffic.dominio.evento.ProduceEventi;
import it.univ.smarttraffic.dominio.intervento.Intervento;
import it.univ.smarttraffic.dominio.intervento.PeriodoPianificato;
import it.univ.smarttraffic.dominio.intervento.PrioritaIntervento;
import it.univ.smarttraffic.dominio.intervento.stato.RapportoFinale;
import it.univ.smarttraffic.dominio.segnalazione.Segnalazione;
import it.univ.smarttraffic.dominio.utente.DisponibilitaSquadra;
import it.univ.smarttraffic.dominio.utente.SquadraOperativa;
import it.univ.smarttraffic.dominio.utente.Utente;
import it.univ.smarttraffic.porte.repository.InterventoRepository;
import it.univ.smarttraffic.porte.repository.SegnalazioneRepository;
import it.univ.smarttraffic.porte.repository.SquadraOperativaRepository;
import it.univ.smarttraffic.porte.repository.TrattoStradaleRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InterventoService {

    private final InterventoRepository interventi;
    private final SegnalazioneRepository segnalazioni;
    private final TrattoStradaleRepository tratti;
    private final SquadraOperativaRepository squadre;
    private final ControlloAccessi accessi;
    private final DiffusoreEventi eventi;

    public InterventoService(InterventoRepository interventi, SegnalazioneRepository segnalazioni,
                             TrattoStradaleRepository tratti, SquadraOperativaRepository squadre,
                             ControlloAccessi accessi, DiffusoreEventi eventi) {
        this.interventi = Objects.requireNonNull(interventi);
        this.segnalazioni = Objects.requireNonNull(segnalazioni);
        this.tratti = Objects.requireNonNull(tratti);
        this.squadre = Objects.requireNonNull(squadre);
        this.accessi = Objects.requireNonNull(accessi);
        this.eventi = Objects.requireNonNull(eventi);
    }


    // le segnalazioni devono essere In verifica, dello stesso tratto e non già collegate
    public Intervento programma(Utente attore, long idTratto, PrioritaIntervento priorita,
                                PeriodoPianificato periodo, Set<Long> idSegnalazioni) {
        return programma(attore, idTratto, priorita, periodo, Intervento.MOTIVO_NON_INDICATO, idSegnalazioni);
    }

    public Intervento programma(Utente attore, long idTratto, PrioritaIntervento priorita,
                                PeriodoPianificato periodo, String motivo, Set<Long> idSegnalazioni) {
        accessi.verifica(attore, Azione.PROGRAMMARE_INTERVENTO);
        Objects.requireNonNull(idSegnalazioni, "L'elenco delle segnalazioni è obbligatorio");
        tratti.trovaPerId(idTratto)
                .orElseThrow(() -> new EntitaNonTrovataException("Tratto stradale", idTratto));

        List<Segnalazione> daCollegare = new ArrayList<>();
        for (Long idSegnalazione : Set.copyOf(idSegnalazioni)) {
            Segnalazione segnalazione = caricaSegnalazione(idSegnalazione);
            verificaCollegabile(segnalazione, idTratto);
            daCollegare.add(segnalazione);
        }

        Intervento intervento = new Intervento(
                interventi.prossimoId(), idTratto, priorita, periodo, motivo, idSegnalazioni);
        for (Segnalazione segnalazione : daCollegare) {
            segnalazione.collegaAIntervento(intervento.getId());
        }

        interventi.salva(intervento);
        daCollegare.forEach(segnalazioni::salva);
        eventi.diffondi(intervento);
        return intervento;
    }

    public Intervento assegnaSquadra(Utente attore, long idIntervento, long idSquadra) {
        accessi.verifica(attore, Azione.ASSEGNARE_SQUADRA);
        Intervento intervento = caricaIntervento(idIntervento);
        SquadraOperativa squadra = caricaSquadra(idSquadra);

        if (!squadra.isDisponibile()) {
            throw new ConflittoException("La squadra '" + squadra.getNome()
                    + "' non è disponibile (stato: " + squadra.getDisponibilita() + ")");
        }

        intervento.assegna(idSquadra);
        squadra.impegna(); // non può fallire: la disponibilità è già stata verificata

        interventi.salva(intervento);
        squadre.salva(squadra);
        eventi.diffondi(intervento);
        return intervento;
    }


    public Intervento avvia(Utente attore, long idIntervento) {
        accessi.verifica(attore, Azione.AVVIARE_INTERVENTO);
        Intervento intervento = caricaIntervento(idIntervento);
        verificaCheOperaPerLaSquadra(attore, intervento);

        intervento.avvia();

        interventi.salva(intervento);
        eventi.diffondi(intervento);
        return intervento;
    }

    public Intervento completa(Utente attore, long idIntervento, RapportoFinale rapporto) {
        accessi.verifica(attore, Azione.COMPLETARE_INTERVENTO);
        Intervento intervento = caricaIntervento(idIntervento);
        SquadraOperativa squadra = verificaCheOperaPerLaSquadra(attore, intervento);

        List<Segnalazione> collegate = new ArrayList<>();
        for (long idSegnalazione : intervento.getIdSegnalazioni()) {
            collegate.add(caricaSegnalazione(idSegnalazione));
        }

        intervento.completa(rapporto);
        for (Segnalazione segnalazione : collegate) {
            if (!segnalazione.getStato().isFinale()) {
                segnalazione.risolvi();
            }
        }
        if (squadra.getDisponibilita() == DisponibilitaSquadra.IMPEGNATA) {
            squadra.libera();
        }

        interventi.salva(intervento);
        collegate.forEach(segnalazioni::salva);
        squadre.salva(squadra);

        List<ProduceEventi> daPubblicare = new ArrayList<>();
        daPubblicare.add(intervento);
        daPubblicare.addAll(collegate);
        eventi.diffondi(daPubblicare);
        return intervento;
    }


    private SquadraOperativa verificaCheOperaPerLaSquadra(Utente attore, Intervento intervento) {
        long idSquadra = intervento.getIdSquadra().orElseThrow(() -> new ConflittoException(
                "L'intervento " + intervento.getId() + " non è ancora assegnato a una squadra"));
        SquadraOperativa squadra = caricaSquadra(idSquadra);
        if (!squadra.getIdMembri().contains(attore.getId())) {
            throw new AccessoNegatoException("L'utente " + attore.getId()
                    + " non fa parte della squadra '" + squadra.getNome()
                    + "' assegnata all'intervento " + intervento.getId());
        }
        return squadra;
    }

    private static void verificaCollegabile(Segnalazione segnalazione, long idTratto) {
        if (segnalazione.getIdTratto() != idTratto) {
            throw new ConflittoException("La segnalazione " + segnalazione.getId()
                    + " riguarda un altro tratto (" + segnalazione.getIdTratto() + ")");
        }
        if (!segnalazione.getStato().consenteCollegamentoIntervento()) {
            throw new ConflittoException("La segnalazione " + segnalazione.getId() + " è nello stato '"
                    + segnalazione.getStato().nome() + "': per essere collegata deve essere 'In verifica'");
        }
        if (segnalazione.getIdIntervento().isPresent()) {
            throw new ConflittoException("La segnalazione " + segnalazione.getId()
                    + " è già collegata all'intervento " + segnalazione.getIdIntervento().getAsLong());
        }
    }

    private Intervento caricaIntervento(long id) {
        return interventi.trovaPerId(id)
                .orElseThrow(() -> new EntitaNonTrovataException("Intervento", id));
    }

    private Segnalazione caricaSegnalazione(long id) {
        return segnalazioni.trovaPerId(id)
                .orElseThrow(() -> new EntitaNonTrovataException("Segnalazione", id));
    }

    private SquadraOperativa caricaSquadra(long id) {
        return squadre.trovaPerId(id)
                .orElseThrow(() -> new EntitaNonTrovataException("Squadra operativa", id));
    }
}
