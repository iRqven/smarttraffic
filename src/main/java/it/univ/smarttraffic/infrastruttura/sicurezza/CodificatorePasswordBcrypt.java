package it.univ.smarttraffic.infrastruttura.sicurezza;

import it.univ.smarttraffic.porte.servizi.CodificatorePassword;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class CodificatorePasswordBcrypt implements CodificatorePassword, PasswordEncoder {

    private final BCryptPasswordEncoder encoder;

    public CodificatorePasswordBcrypt(@Value("${smarttraffic.sicurezza.bcrypt-costo:10}") int costo) {
        this.encoder = new BCryptPasswordEncoder(costo);
    }

    @Override
    public String codifica(String passwordInChiaro) {
        if (passwordInChiaro == null) {
            throw new IllegalArgumentException("La password è obbligatoria");
        }
        return encoder.encode(passwordInChiaro);
    }

    @Override
    public boolean corrisponde(String passwordInChiaro, String hash) {
        if (passwordInChiaro == null || hash == null) {
            return false;
        }
        return encoder.matches(passwordInChiaro, hash);
    }


    @Override
    public String encode(CharSequence rawPassword) {
        return codifica(rawPassword.toString());
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        return corrisponde(rawPassword == null ? null : rawPassword.toString(), encodedPassword);
    }
}
