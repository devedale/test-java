package rubrica.validation;

import rubrica.exception.ValidationException;

/**
 * Valida nome e cognome (UNIT-008).
 *
 * Regole: non null, non vuoto, lunghezza 1–100 caratteri.
 * Stateless: può essere istanziato una volta e riusato.
 *
 * Il parametro fieldName è incluso nel messaggio di errore per orientare
 * l'utente ("Il campo 'nome' non può essere vuoto") senza creare un validator
 * separato per nome e uno per cognome — le regole sono identiche.
 */
public class NameValidator {

    private static final int MAX_LENGTH = 100;

    public void validate(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(
                "Il campo '" + fieldName + "' non può essere vuoto.");
        }
        if (value.length() > MAX_LENGTH) {
            throw new ValidationException(
                "Il campo '" + fieldName + "' non può superare " + MAX_LENGTH + " caratteri.");
        }
    }
}
