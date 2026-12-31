package it.univ.smarttraffic.infrastruttura.sicurezza;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import it.univ.smarttraffic.dominio.utente.Utente;
import it.univ.smarttraffic.porte.servizi.EmettitoreToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

// Il segreto arriva da configurazione (JWT_SEGRETO), deve avere almeno 32 byte e non va mai messo nel codice
@Component
public class EmettitoreTokenJwt implements EmettitoreToken {

    private static final int LUNGHEZZA_MINIMA_SEGRETO = 32;

    private final SecretKey chiave;
    private final Duration durata;
    private final Clock orologio;

    @Autowired
    public EmettitoreTokenJwt(@Value("${smarttraffic.sicurezza.jwt-segreto:}") String segreto,
                              @Value("${smarttraffic.sicurezza.jwt-durata-minuti:60}") long durataMinuti,
                              Clock orologio) {
        byte[] byteSegreto = segreto == null ? new byte[0] : segreto.getBytes(StandardCharsets.UTF_8);
        if (byteSegreto.length < LUNGHEZZA_MINIMA_SEGRETO) {
            throw new IllegalStateException("smarttraffic.sicurezza.jwt-segreto (JWT_SEGRETO) deve avere almeno "
                    + LUNGHEZZA_MINIMA_SEGRETO + " caratteri");
        }
        if (durataMinuti < 1) {
            throw new IllegalStateException("smarttraffic.sicurezza.jwt-durata-minuti deve essere almeno 1");
        }
        this.chiave = Keys.hmacShaKeyFor(byteSegreto);
        this.durata = Duration.ofMinutes(durataMinuti);
        this.orologio = orologio;
    }

    @Override
    public String emetti(Utente utente) {
        Instant adesso = orologio.instant();
        return Jwts.builder()
                .subject(Long.toString(utente.getId()))
                .claim("ruolo", utente.getRuolo().name())
                .issuedAt(Date.from(adesso))
                .expiration(Date.from(adesso.plus(durata)))
                .signWith(chiave)
                .compact();
    }

    @Override
    public Optional<Long> idUtenteDa(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        try {
            String soggetto = Jwts.parser()
                    .verifyWith(chiave)
                    .clock(() -> Date.from(orologio.instant()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
            return Optional.of(Long.parseLong(soggetto));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
