package rubrica.exception;

/**
 * Lanciata dal Repository quando un indice o ID non corrisponde ad alcun contatto (UNIT-013).
 * Il Service la cattura e la converte in messaggio utente tramite JOptionPane.
 */
public class ContactNotFoundException extends RuntimeException {

    public ContactNotFoundException(String message) {
        super(message);
    }
}
