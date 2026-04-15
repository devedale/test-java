package rubrica.view;

import rubrica.exception.ValidationException;
import rubrica.model.Persona;
import rubrica.service.PersonaService;

import javax.swing.*;
import java.awt.*;

/**
 * Finestra editor per creazione e modifica di un contatto (UNIT-015).
 *
 * Modale: blocca la MainWindow finché non viene chiusa.
 * Riceve la persona da modificare (o null per un nuovo contatto) e l'indice
 * necessario per aggiorna(). L'indice -1 segnala una nuova aggiunta.
 *
 * La ValidationException lanciata dal service viene intercettata qui:
 * l'editor rimane aperto e il messaggio viene mostrato con JOptionPane.
 * Questo permette all'utente di correggere i dati senza dover riaprire la finestra.
 */
public class EditorPersonaWindow extends JDialog {

    private final PersonaService service;
    private final Persona personaOriginale;
    private final int indice;

    private final JTextField txtNome      = new JTextField(20);
    private final JTextField txtCognome   = new JTextField(20);
    private final JTextField txtIndirizzo = new JTextField(20);
    private final JTextField txtTelefono  = new JTextField(20);
    private final JTextField txtEta       = new JTextField(5);

    /**
     * @param parent   finestra padre per centrare il dialogo
     * @param service  PersonaService per aggiungi/aggiorna
     * @param persona  contatto da modificare, oppure null per nuova aggiunta
     * @param indice   posizione nella lista per aggiorna(); -1 per aggiungi()
     */
    public EditorPersonaWindow(Frame parent, PersonaService service,
                               Persona persona, int indice) {
        super(parent, persona == null ? "Nuova Persona" : "Editor Persona", true);
        this.service          = service;
        this.personaOriginale = persona;
        this.indice           = indice;

        if (persona != null) {
            popolaCampi(persona);
        }

        costruisciLayout();
        pack();
        setLocationRelativeTo(parent);
    }

    // -------------------------------------------------------------------------
    // Layout
    // -------------------------------------------------------------------------

    private void costruisciLayout() {
        JPanel pannelloCampi = new JPanel(new GridLayout(5, 2, 4, 4));
        pannelloCampi.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        pannelloCampi.add(new JLabel("Nome:"));
        pannelloCampi.add(txtNome);
        pannelloCampi.add(new JLabel("Cognome:"));
        pannelloCampi.add(txtCognome);
        pannelloCampi.add(new JLabel("Indirizzo:"));
        pannelloCampi.add(txtIndirizzo);
        pannelloCampi.add(new JLabel("Telefono:"));
        pannelloCampi.add(txtTelefono);
        pannelloCampi.add(new JLabel("Età:"));
        pannelloCampi.add(txtEta);

        JButton btnSalva   = new JButton("Salva");
        JButton btnAnnulla = new JButton("Annulla");

        btnSalva.addActionListener(e -> salva());
        btnAnnulla.addActionListener(e -> dispose());

        JPanel pannelloPulsanti = new JPanel();
        pannelloPulsanti.add(btnSalva);
        pannelloPulsanti.add(btnAnnulla);

        setLayout(new BorderLayout());
        add(pannelloCampi, BorderLayout.CENTER);
        add(pannelloPulsanti, BorderLayout.SOUTH);
    }

    // -------------------------------------------------------------------------
    // Azioni
    // -------------------------------------------------------------------------

    private void salva() {
        int eta;
        try {
            eta = Integer.parseInt(txtEta.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Il campo 'età' deve essere un numero intero.",
                "Valore non valido",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        Persona p = new Persona(
            txtNome.getText().trim(),
            txtCognome.getText().trim(),
            txtIndirizzo.getText().trim(),
            txtTelefono.getText().trim(),
            eta
        );

        try {
            if (indice < 0) {
                service.aggiungi(p);
            } else {
                service.aggiorna(indice, p);
            }
            dispose();
        } catch (ValidationException ex) {
            // L'editor rimane aperto: l'utente corregge i dati senza ripartire da zero
            JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Dati non validi",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void popolaCampi(Persona p) {
        txtNome.setText(p.getNome());
        txtCognome.setText(p.getCognome());
        txtIndirizzo.setText(p.getIndirizzo());
        txtTelefono.setText(p.getTelefono());
        txtEta.setText(String.valueOf(p.getEta()));
    }
}
