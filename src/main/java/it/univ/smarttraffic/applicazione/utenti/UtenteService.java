package it.univ.smarttraffic.applicazione.utenti;

import it.univ.smarttraffic.applicazione.comune.ConflittoException;
import it.univ.smarttraffic.applicazione.sicurezza.Azione;
import it.univ.smarttraffic.applicazione.sicurezza.ControlloAccessi;
import it.univ.smarttraffic.dominio.comune.Email;
import it.univ.smarttraffic.dominio.utente.Ruolo;
import it.univ.smarttraffic.dominio.utente.Utente;
import it.univ.smarttraffic.porte.repository.CredenzialiRepository;
import it.univ.smarttraffic.porte.repository.UtenteRepository;
import it.univ.smarttraffic.porte.servizi.CodificatorePassword;
import it.univ.smarttraffic.porte.servizi.EmettitoreToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

// La password non è mai salvata né registrata nei log
@Service
@Transactional
public class UtenteService {

    public static final int LUNGHEZZA_MINIMA_PASSWORD = 8;
    // Limite superiore: BCrypt considera solo i primi 72 byte, quindi password più lunghe sarebbero troncate in silenzio
    public static final int LUNGHEZZA_MASSIMA_PASSWORD = 72;

    private final UtenteRepository utenti;
    private final CredenzialiRepository credenziali;
    private final CodificatorePassword codificatore;
    private final ControlloAccessi accessi;
    private final EmettitoreToken token;
    private final String hashFittizio;

    public UtenteService(UtenteRepository utenti, CredenzialiRepository credenziali,
                         CodificatorePassword codificatore, ControlloAccessi accessi,
                         EmettitoreToken token) {
        this.utenti = Objects.requireNonNull(utenti);
        this.credenziali = Objects.requireNonNull(credenziali);
        this.codificatore = Objects.requireNonNull(codificatore);
        this.accessi = Objects.requireNonNull(accessi);
        this.token = Objects.requireNonNull(token);
        this.hashFittizio = codificatore.codifica("password-fittizia-non-valida");
    }

    public Utente registra(Utente attore, String nome, String email, String password, Ruolo ruolo) {
        Ruolo ruoloEffettivo = ruolo == null ? Ruolo.CITTADINO : ruolo;
        if (ruoloEffettivo != Ruolo.CITTADINO) {
            accessi.verifica(attore, Azione.GESTIRE_UTENTI);
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Il nome è obbligatorio");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("L'e-mail è obbligatoria");
        }
        verificaPassword(password);

        Email indirizzo = new Email(email);
        if (utenti.trovaPerEmail(indirizzo).isPresent()) {
            throw new ConflittoException("L'e-mail " + indirizzo + " è già registrata");
        }
        Utente nuovo = new Utente(utenti.prossimoId(), nome, indirizzo, ruoloEffettivo);
        utenti.salva(nuovo);
        credenziali.salva(nuovo.getId(), codificatore.codifica(password));
        return nuovo;
    }

    @Transactional(readOnly = true)
    public Accesso accedi(String email, String password) {
        Utente utente = autentica(email, password);
        return new Accesso(utente, token.emetti(utente));
    }

    public record Accesso(Utente utente, String token) {
    }

    @Transactional(readOnly = true)
    public Utente autentica(String email, String password) {
        Email indirizzo;
        try {
            indirizzo = new Email(email == null ? "" : email);
        } catch (IllegalArgumentException e) {
            codificatore.corrisponde(String.valueOf(password), hashFittizio);
            throw new CredenzialiErrateException();
        }
        Utente utente = utenti.trovaPerEmail(indirizzo).orElse(null);
        String hash = utente == null ? null : credenziali.trovaHash(utente.getId()).orElse(null);
        boolean corretta = codificatore.corrisponde(password == null ? "" : password,
                hash == null ? hashFittizio : hash);
        if (utente == null || hash == null || !corretta) {
            throw new CredenzialiErrateException();
        }
        return utente;
    }

    private static void verificaPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("La password è obbligatoria");
        }
        if (password.length() < LUNGHEZZA_MINIMA_PASSWORD
                || password.getBytes(StandardCharsets.UTF_8).length > LUNGHEZZA_MASSIMA_PASSWORD) {
            throw new IllegalArgumentException("La password deve avere da " + LUNGHEZZA_MINIMA_PASSWORD
                    + " a " + LUNGHEZZA_MASSIMA_PASSWORD + " caratteri");
        }
    }
}
