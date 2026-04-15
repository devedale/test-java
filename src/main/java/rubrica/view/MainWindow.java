package rubrica.view;

import rubrica.exception.ValidationException;
import rubrica.model.Persona;
import rubrica.service.PersonaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Finestra principale dell'applicazione (UNIT-014).
 *
 * Struttura: JTable al centro con colonne Nome/Cognome/Telefono (RF-01),
 * tre pulsanti in BorderLayout.SOUTH (Nuovo, Modifica, Elimina).
 *
 * La tabella è non editabile direttamente: ogni modifica avviene tramite
 * EditorPersonaWindow (finestra modale). Questo vincolo semplifica la
 * sincronizzazione tra View e Model di Swing.
 *
 * Gli indici di riga della JTable corrispondono direttamente agli indici
 * della lista gestita da PersonaService — valido finché non si introduce
 * ordinamento o filtro sulla JTable.
 */
public class MainWindow extends JFrame {

    private final PersonaService service;

    private final DefaultTableModel tableModel;
    private final JTable table;

    public MainWindow(PersonaService service) {
        super("Rubrica");
        this.service = service;

        // --- Tabella ---
        tableModel = new DefaultTableModel(new String[]{"Nome", "Cognome", "Telefono"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // La modifica avviene esclusivamente tramite EditorPersonaWindow
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // --- Pulsanti ---
        JButton btnNuovo    = new JButton("Nuovo");
        JButton btnModifica = new JButton("Modifica");
        JButton btnElimina  = new JButton("Elimina");

        btnNuovo.addActionListener(e -> apriEditorNuovo());
        btnModifica.addActionListener(e -> apriEditorModifica());
        btnElimina.addActionListener(e -> eliminaSelezionato());

        JPanel pannelloPulsanti = new JPanel();
        pannelloPulsanti.add(btnNuovo);
        pannelloPulsanti.add(btnModifica);
        pannelloPulsanti.add(btnElimina);

        // --- Layout ---
        setLayout(new BorderLayout());
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(pannelloPulsanti, BorderLayout.SOUTH);

        // --- Proprietà frame ---
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);

        aggiornaTabellaCompleta();
    }

    // -------------------------------------------------------------------------
    // Azioni pulsanti
    // -------------------------------------------------------------------------

    private void apriEditorNuovo() {
        EditorPersonaWindow editor = new EditorPersonaWindow(this, service, null, -1);
        editor.setVisible(true);
        aggiornaTabellaCompleta();
    }

    private void apriEditorModifica() {
        int rigaSelezionata = table.getSelectedRow();
        if (rigaSelezionata < 0) {
            JOptionPane.showMessageDialog(this,
                "Selezionare una persona dalla lista.",
                "Nessuna selezione",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<Persona> persone = service.getAll();
        Persona selezionata = persone.get(rigaSelezionata);
        EditorPersonaWindow editor = new EditorPersonaWindow(
            this, service, selezionata, rigaSelezionata);
        editor.setVisible(true);
        aggiornaTabellaCompleta();
    }

    private void eliminaSelezionato() {
        int rigaSelezionata = table.getSelectedRow();
        if (rigaSelezionata < 0) {
            JOptionPane.showMessageDialog(this,
                "Selezionare una persona dalla lista.",
                "Nessuna selezione",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<Persona> persone = service.getAll();
        Persona selezionata = persone.get(rigaSelezionata);

        // Messaggio: "Eliminare la persona COGNOME Nome?" — toString() restituisce "cognome nome"
        int risposta = JOptionPane.showConfirmDialog(this,
            "Eliminare la persona " + selezionata + "?",
            "Conferma eliminazione",
            JOptionPane.YES_NO_OPTION);

        if (risposta == JOptionPane.YES_OPTION) {
            service.elimina(rigaSelezionata);
            aggiornaTabellaCompleta();
        }
    }

    // -------------------------------------------------------------------------
    // Aggiornamento tabella
    // -------------------------------------------------------------------------

    /**
     * Riscrive l'intera tabella a partire dalla lista corrente del service.
     * Chiamato dopo ogni operazione che altera la lista.
     */
    private void aggiornaTabellaCompleta() {
        tableModel.setRowCount(0);
        for (Persona p : service.getAll()) {
            tableModel.addRow(new Object[]{p.getNome(), p.getCognome(), p.getTelefono()});
        }
    }
}
