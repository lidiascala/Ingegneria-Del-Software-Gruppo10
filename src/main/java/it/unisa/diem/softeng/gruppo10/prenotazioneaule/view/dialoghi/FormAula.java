/**
 * @file FormAula.java
 * @brief Finestra di dialogo modale per inserimento e modifica di un'aula (`IU3`, `IU4`).
 * @author Manuel Sabato
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.dialoghi;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Aula;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.KeyboardFocusManager;
import java.awt.Window;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * @class FormAula
 * @brief Raccoglie i dati di un'aula mantenendo aperta la finestra finche la validazione del controller non ha successo (`IU21.1`).
 */
public class FormAula {

    private static final Color ROSSO_ERRORE = new Color(160, 25, 30);
    private final Map<String, JTextField> campi = new LinkedHashMap<>();
    private final Map<String, JLabel> errori = new LinkedHashMap<>();
    private final JPanel righe = new JPanel(new GridLayout(0, 1, 0, 6));
    private final JLabel erroreGenerale = new JLabel(" ");
    private final JButton conferma = new JButton("Conferma");
    private BooleanSupplier verifica;
    private boolean confermato;

    /**
     * @brief Costruisce il form in modalita inserimento di una nuova aula (`IU3`).
     */
    public FormAula() {
        Consumer<String> validaCampo = campo -> {
            String valore = campi.get(campo).getText().trim();
            String errore = " ";
            if (valore.isEmpty()) {
                errore = "Campo obbligatorio.";
            } else if ("codice".equals(campo)
                    && !valore.codePoints().allMatch(Character::isLetterOrDigit)) {
                errore = "Usare solo lettere e cifre.";
            } else if ("piano".equals(campo) || "capienza".equals(campo)) {
                try {
                    int numero = Integer.parseInt(valore);
                    if ("capienza".equals(campo) && numero < 1) {
                        errore = "Indicare almeno un posto.";
                    }
                } catch (NumberFormatException e) {
                    errore = "Indicare un numero intero valido.";
                }
            }
            errori.get(campo).setText(errore);
            erroreGenerale.setText(" ");
            boolean campiValidi = errori.values().stream()
                    .allMatch(etichetta -> etichetta.getText().trim().isEmpty());
            conferma.setEnabled(verifica != null && campiValidi);
        };

        String[] chiavi = {"codice", "nome", "edificio", "piano", "capienza"};
        String[] titoli = {"Codice", "Nome", "Edificio", "Piano", "Capienza"};
        for (int i = 0; i < chiavi.length; i++) {
            String chiave = chiavi[i];
            JTextField input = new JTextField(32);
            JLabel etichetta = new JLabel(titoli[i]);
            etichetta.setLabelFor(input);
            JLabel errore = new JLabel("Campo obbligatorio.");
            errore.setForeground(ROSSO_ERRORE);
            campi.put(chiave, input);
            errori.put(chiave, errore);

            JPanel riga = new JPanel(new BorderLayout());
            riga.add(etichetta, BorderLayout.NORTH);
            riga.add(input, BorderLayout.CENTER);
            riga.add(errore, BorderLayout.SOUTH);
            righe.add(riga);

            input.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent evento) {
                    validaCampo.accept(chiave);
                }

                @Override
                public void removeUpdate(DocumentEvent evento) {
                    validaCampo.accept(chiave);
                }

                @Override
                public void changedUpdate(DocumentEvent evento) {
                    validaCampo.accept(chiave);
                }
            });
        }
        conferma.addActionListener(evento -> {
            if (verifica.getAsBoolean()) {
                confermato = true;
                SwingUtilities.getWindowAncestor(conferma).dispose();
            }
        });
        erroreGenerale.setForeground(ROSSO_ERRORE);
        conferma.setEnabled(false);
    }

    /**
     * @brief Costruisce il form in modalita modifica precompilando i campi con i dati dell'aula esistente (`IU4`).
     *
     * Il campo del codice identificativo viene mostrato ma reso non modificabile (`ED1.1`).
     *
     * @param[in] aula Aula da modificare.
     * @pre `aula != null`
     */
    public FormAula(Aula aula) {
        this();
        Objects.requireNonNull(aula, "Indicare l'aula da modificare.");
        campi.get("codice").setText(aula.getCodice());
        campi.get("codice").setEditable(false);
        campi.get("nome").setText(aula.getNome());
        campi.get("edificio").setText(aula.getEdificio());
        campi.get("piano").setText(Integer.toString(aula.getPiano()));
        campi.get("capienza").setText(Integer.toString(aula.getCapienza()));
    }

    /**
     * @brief Mostra il dialogo in modo modale e attende conferma o annullamento da parte dell'Addetto.
     *
     * @return `true` se l'Addetto ha confermato e la verifica di `setOnConferma` ha dato esito positivo, `false` se annullato.
     */
    public boolean mostra() {
        Window proprietario = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
        String titolo = campi.get("codice").isEditable() ? "Nuova aula" : "Modifica aula";
        JDialog dialogo = new JDialog(proprietario, titolo, Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JButton annulla = new JButton("Annulla");
        annulla.addActionListener(evento -> dialogo.dispose());
        JPanel pulsanti = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        pulsanti.add(annulla);
        pulsanti.add(conferma);
        JPanel fondo = new JPanel(new BorderLayout());
        fondo.add(erroreGenerale, BorderLayout.NORTH);
        fondo.add(pulsanti, BorderLayout.SOUTH);
        JPanel contenuto = new JPanel(new BorderLayout(0, 8));
        contenuto.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));
        contenuto.add(righe, BorderLayout.CENTER);
        contenuto.add(fondo, BorderLayout.SOUTH);
        dialogo.setContentPane(contenuto);
        dialogo.getRootPane().setDefaultButton(conferma);
        dialogo.getRootPane().registerKeyboardAction(evento -> dialogo.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);

        confermato = false;
        dialogo.pack();
        dialogo.setLocationRelativeTo(proprietario);
        dialogo.setVisible(true);
        return confermato;
    }

    /**
     * @brief Imposta il controllo di conferma eseguito dal controller prima di chiudere il dialogo (`IU3`, `IU4`).
     *
     * Consente di lasciare aperta la finestra preservando i dati inseriti in caso di errore su `Archivio`.
     *
     * @param[in] verifica `BooleanSupplier` che restituisce `true` se il salvataggio riesce e il form puo chiudersi.
     */
    public void setOnConferma(BooleanSupplier verifica) {
        this.verifica = Objects.requireNonNull(verifica, "Indicare la verifica di conferma.");
        boolean campiValidi = errori.values().stream()
                .allMatch(etichetta -> etichetta.getText().trim().isEmpty());
        conferma.setEnabled(verifica != null && campiValidi);
    }

    /**
     * @brief Restituisce il codice identificativo inserito nel form (`ED1.1`).
     *
     * @return Il codice aula inserito.
     */
    public String getCodice() {
        return campi.get("codice").getText().trim();
    }

    /**
     * @brief Restituisce il nome dell'aula inserito nel form (`ED1.2`).
     *
     * @return Il nome dell'aula.
     */
    public String getNome() {
        return campi.get("nome").getText().trim();
    }

    /**
     * @brief Restituisce l'edificio inserito nel form (`ED1.3`).
     *
     * @return La denominazione dell'edificio.
     */
    public String getEdificio() {
        return campi.get("edificio").getText().trim();
    }

    /**
     * @brief Restituisce il piano inserito nel form (`ED1.4`).
     *
     * @return Il numero del piano.
     */
    public int getPiano() {
        return Integer.parseInt(campi.get("piano").getText().trim());
    }

    /**
     * @brief Restituisce la capienza inserita nel form (`ED1.5`).
     *
     * @return Il numero di posti disponibili.
     */
    public int getCapienza() {
        return Integer.parseInt(campi.get("capienza").getText().trim());
    }

    /**
     * @brief Mostra un messaggio di errore accanto al campo specificato mantenendo i dati nel form (`IU21.1`, `NF9.2`).
     *
     * @param[in] campo Nome del campo non valido.
     * @param[in] messaggio Testo descrittivo dell'errore.
     */
    public void mostraErroreCampo(String campo, String messaggio) {
        JLabel etichetta = errori.getOrDefault(campo, erroreGenerale);
        etichetta.setText(messaggio == null || messaggio.trim().isEmpty()
                ? "Verificare i dati inseriti." : messaggio);
        if (etichetta != erroreGenerale) {
            conferma.setEnabled(false);
        }
        Window finestra = SwingUtilities.getWindowAncestor(righe);
        if (finestra != null && finestra.isShowing()) {
            finestra.pack();
        }
    }
}
