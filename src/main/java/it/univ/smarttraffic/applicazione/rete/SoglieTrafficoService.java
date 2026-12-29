package it.univ.smarttraffic.applicazione.rete;

import it.univ.smarttraffic.applicazione.sicurezza.Azione;
import it.univ.smarttraffic.applicazione.sicurezza.ControlloAccessi;
import it.univ.smarttraffic.dominio.rete.classificazione.ClassificatoreConfigurabile;
import it.univ.smarttraffic.dominio.rete.classificazione.SoglieTraffico;
import it.univ.smarttraffic.dominio.utente.Utente;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class SoglieTrafficoService {

    private final ClassificatoreConfigurabile classificatore;
    private final ControlloAccessi accessi;

    public SoglieTrafficoService(ClassificatoreConfigurabile classificatore, ControlloAccessi accessi) {
        this.classificatore = Objects.requireNonNull(classificatore);
        this.accessi = Objects.requireNonNull(accessi);
    }

    public SoglieTraffico consulta(Utente attore) {
        accessi.verifica(attore, Azione.CONFIGURARE_SOGLIE_TRAFFICO);
        return classificatore.soglie();
    }

    public SoglieTraffico aggiorna(Utente attore, double regolare, double rallentato) {
        accessi.verifica(attore, Azione.CONFIGURARE_SOGLIE_TRAFFICO);
        SoglieTraffico nuove = new SoglieTraffico(regolare, rallentato);
        classificatore.impostaSoglie(nuove);
        return nuove;
    }
}
