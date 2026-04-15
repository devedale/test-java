package rubrica.validation;

import rubrica.exception.ValidationException;

/**
 * Valida l'età di un contatto (UNIT-010).
 *
 * Regola: range 0–120 inclusi.
 * Il limite 120 è il record documentato di longevità umana — funge da
 * guardia contro inserimenti errati (es. anno di nascita inserito al posto dell'età).
 */
public class AgeValidator {

    private static final int MIN_ETA = 0;
    private static final int MAX_ETA = 120;

    public void validate(int eta) {
        if (eta < MIN_ETA || eta > MAX_ETA) {
            throw new ValidationException(
                "L'età deve essere compresa tra " + MIN_ETA + " e " + MAX_ETA +
                ". Valore inserito: " + eta + ".");
        }
    }
}
