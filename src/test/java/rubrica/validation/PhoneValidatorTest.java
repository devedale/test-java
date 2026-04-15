package rubrica.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import rubrica.exception.ValidationException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di modulo per PhoneValidator (UNIT-009).
 *
 * Regole verificate (da shared-state.yaml):
 *   - non vuoto
 *   - solo cifre, con +, -, spazi ammessi opzionalmente
 *   - lunghezza 5–15 caratteri dopo normalizzazione (rimozione spazi e trattini)
 *
 * Fase TDD: RED — la classe non esiste ancora.
 */
@DisplayName("PhoneValidator — regole numero di telefono")
class PhoneValidatorTest {

    private PhoneValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PhoneValidator();
    }

    @Test
    @DisplayName("Numero di sole cifre valido")
    void validate_telefonoNumericoValido_nonLanciaEccezione() {
        assertDoesNotThrow(() -> validator.validate("0612345"));
    }

    @Test
    @DisplayName("Numero con prefisso internazionale (+39) è accettato")
    void validate_telefonoConPrefisso_nonLanciaEccezione() {
        assertDoesNotThrow(() -> validator.validate("+39 06 12345"));
    }

    @Test
    @DisplayName("Stringa vuota lancia ValidationException")
    void validate_telefonoVuoto_lanciaValidationException() {
        assertThrows(ValidationException.class, () -> validator.validate(""));
    }

    @Test
    @DisplayName("Null lancia ValidationException")
    void validate_telefonoNull_lanciaValidationException() {
        assertThrows(ValidationException.class, () -> validator.validate(null));
    }

    @ParameterizedTest(name = "Telefono con lettere ''{0}'' — deve fallire")
    @ValueSource(strings = {"abc123", "06-CASA", "telefono"})
    @DisplayName("Lettere non ammesse nel numero di telefono")
    void validate_telefonoConLettere_lanciaValidationException(String tel) {
        assertThrows(ValidationException.class, () -> validator.validate(tel));
    }

    @Test
    @DisplayName("Numero di 4 cifre è troppo corto (minimo 5 dopo normalizzazione)")
    void validate_telefonoTroppoCorto_lanciaValidationException() {
        assertThrows(ValidationException.class, () -> validator.validate("0612"));
    }

    @Test
    @DisplayName("Numero di esattamente 5 cifre è accettato (boundary minimo)")
    void validate_telefono5Cifre_nonLanciaEccezione() {
        assertDoesNotThrow(() -> validator.validate("06123"));
    }

    @Test
    @DisplayName("Numero di 15 cifre è accettato (boundary massimo)")
    void validate_telefono15Cifre_nonLanciaEccezione() {
        assertDoesNotThrow(() -> validator.validate("123456789012345"));
    }

    @Test
    @DisplayName("Numero di 16 cifre supera il limite massimo")
    void validate_telefono16Cifre_lanciaValidationException() {
        assertThrows(ValidationException.class,
            () -> validator.validate("1234567890123456"));
    }
}
