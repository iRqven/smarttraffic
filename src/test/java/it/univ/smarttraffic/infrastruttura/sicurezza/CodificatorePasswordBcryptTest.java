package it.univ.smarttraffic.infrastruttura.sicurezza;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodificatorePasswordBcryptTest {

    private final CodificatorePasswordBcrypt codificatore = new CodificatorePasswordBcrypt(4);

    @Test
    void laPasswordCorrettaCorrispondeEQuellaErrataNo() {
        String hash = codificatore.codifica("Segreta-123");
        assertTrue(codificatore.corrisponde("Segreta-123", hash));
        assertFalse(codificatore.corrisponde("segreta-123", hash));
        assertFalse(codificatore.corrisponde("", hash));
    }

    @Test
    void lHashEBcryptConCostoESaleCasualeENonContieneLaPassword() {
        String h1 = codificatore.codifica("stessa-password");
        String h2 = codificatore.codifica("stessa-password");
        assertTrue(h1.matches("\\$2[aby]\\$04\\$.{53}"), h1);
        assertFalse(h1.contains("stessa-password"));
        assertNotEquals(h1, h2, "il sale casuale rende diversi gli hash della stessa password");
        assertTrue(codificatore.corrisponde("stessa-password", h2));
    }

    @Test
    void ilCostoEScrittoNellHashQuindiSiPuoAlzareSenzaInvalidareIVecchiHash() {
        String vecchio = new CodificatorePasswordBcrypt(5).codifica("password-vecchia");
        assertTrue(codificatore.corrisponde("password-vecchia", vecchio));
    }

    @Test
    void ilContrattoPasswordEncoderDiSpringSecurityDaLoStessoRisultato() {
        String hash = codificatore.encode("abc-12345");
        assertTrue(codificatore.matches("abc-12345", hash));
        assertTrue(codificatore.corrisponde("abc-12345", hash));
    }

    @Test
    void valoriNulliOMalformatiNonCorrispondonoMaiENonLanciano() {
        assertFalse(codificatore.corrisponde("x", "non-un-hash"));
        assertFalse(codificatore.corrisponde(null, codificatore.codifica("x")));
        assertFalse(codificatore.corrisponde("x", null));
        assertThrows(IllegalArgumentException.class, () -> codificatore.codifica(null));
        assertThrows(IllegalArgumentException.class, () -> new CodificatorePasswordBcrypt(3));
        assertEquals(60, codificatore.codifica("x").length());
    }
}
