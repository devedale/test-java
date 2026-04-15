package rubrica.validation;

import rubrica.exception.ValidationException;

/**
 * Valida il numero di telefono (UNIT-009).
 *
 * Regole:
 *   - non null, non vuoto
 *   - solo cifre (con +, -, spazi ammessi come separatori)
 *   - lunghezza 5–15 cifre dopo normalizzazione (rimozione di +, -, spazi)
 *
 * La normalizzazione prima del controllo lunghezza permette di accettare
 * formati internazionali (+39 06 12345) senza allentare il vincolo sulle cifre.
 */
public class PhoneValidator {

    private static final int MIN_DIGITS = 5;
    private static final int MAX_DIGITS = 15;

    /** Pattern: cifre, spazi, +, - sono gli unici caratteri ammessi. */
    private static final String ALLOWED_PATTERN = "[0-9+\\- ]+";

    public void validate(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new ValidationException("Il numero di telefono non può essere vuoto.");
        }
        if (!telefono.matches(ALLOWED_PATTERN)) {
            throw new ValidationException(
                "Il numero di telefono contiene caratteri non validi. " +
                "Sono ammessi solo cifre, +, - e spazi.");
        }
        // Normalizzazione: conta solo le cifre effettive
        String soloDigits = telefono.replaceAll("[^0-9]", "");
        if (soloDigits.length() < MIN_DIGITS) {
            throw new ValidationException(
                "Il numero di telefono deve contenere almeno " + MIN_DIGITS + " cifre.");
        }
        if (soloDigits.length() > MAX_DIGITS) {
            throw new ValidationException(
                "Il numero di telefono non può superare " + MAX_DIGITS + " cifre.");
        }
    }
}
