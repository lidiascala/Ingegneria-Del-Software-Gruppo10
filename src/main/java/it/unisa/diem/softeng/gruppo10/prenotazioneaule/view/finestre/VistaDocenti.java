/**
 * @file VistaDocenti.java
 * @brief Vista dell'area funzionale dedicata alla gestione dei docenti (`IU8`-`IU12`).
 * @author Andrea Sabatino Ripa
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Docente;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @class VistaDocenti
 * @brief Espone la tabella dei docenti, i controlli di ricerca e le callback verso `ControllerDocenti`.
 */
public class VistaDocenti {

    private static final String FXML_FILE = "VistaDocenti.fxml";
    private static final String CRITERIO_COGNOME = "Cognome";
    private static final String CRITERIO_NOME = "Nome";
    private static final String CRITERIO_EMAIL = "E-mail";
    private static final String MSG_ARCHIVIO_VUOTO = "Nessun docente presente in archivio.";
    private static final String MSG_NESSUN_RISULTATO = "Nessun docente soddisfa il criterio di ricerca.";

    private final Parent radice;
    private final ObservableList<Docente> datiTabella;
    private final Label etichettaPlaceholder;

    @FXML private ComboBox<String> comboCriterio;
    @FXML private TextField campoRicerca;
    @FXML private Button btnCerca;
    @FXML private Button btnRimuoviCriterio;
    @FXML private TableView<Docente> tabellaDocenti;
    @FXML private TableColumn<Docente, String> colCognome;
    @FXML private TableColumn<Docente, String> colNome;
    @FXML private TableColumn<Docente, String> colEmail;
    @FXML private Button btnInserisci;
    @FXML private Button btnModifica;
    @FXML private Button btnElimina;
    @FXML private Label etichettaConteggio;

    private Runnable onCerca;
    private Runnable onRimuoviCriterio;
    private Runnable onInserisci;
    private Runnable onModifica;
    private Runnable onElimina;

    /**
     * @brief Costruisce e inizializza la vista grafica per l'area Docenti caricando `VistaDocenti.fxml`.
     */
    public VistaDocenti() {
        this.datiTabella = FXCollections.observableArrayList();
        this.etichettaPlaceholder = new Label(MSG_ARCHIVIO_VUOTO);
        this.radice = caricaFxml();
        inizializzaControlli();
    }

    Parent getRadice() {
        return radice;
    }

    private Parent caricaFxml() {
        URL risorsa = getClass().getResource(FXML_FILE);
        if (risorsa == null) {
            throw new IllegalStateException("File FXML non trovato: " + FXML_FILE);
        }
        FXMLLoader loader = new FXMLLoader(risorsa);
        loader.setController(this);
        try {
            return loader.load();
        } catch (IOException ex) {
            throw new IllegalStateException("Impossibile caricare " + FXML_FILE, ex);
        }
    }

    private void inizializzaControlli() {
        comboCriterio.getItems().setAll(
                CRITERIO_COGNOME,
                CRITERIO_NOME,
                CRITERIO_EMAIL);

        comboCriterio.setValue(CRITERIO_COGNOME);
        tabellaDocenti.setItems(datiTabella);
        tabellaDocenti.setPlaceholder(etichettaPlaceholder);
        tabellaDocenti.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        colCognome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCognome()));
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        tabellaDocenti.getSelectionModel().selectedItemProperty().addListener((obs, vecchio, nuovo) -> {

            boolean nessunaSelezione = nuovo == null;

            btnModifica.setDisable(nessunaSelezione);
            btnElimina.setDisable(nessunaSelezione);
        });

        aggiornaSuggerimentoRicerca();

        comboCriterio.valueProperty().addListener((obs, prima, dopo) -> aggiornaSuggerimentoRicerca());
        campoRicerca.setOnAction(e -> VistaPrincipale.esegui(onCerca));
        btnCerca.setOnAction(e -> VistaPrincipale.esegui(onCerca));

        btnRimuoviCriterio.setOnAction(e -> {
            campoRicerca.clear();
            comboCriterio.setValue(CRITERIO_COGNOME);
            VistaPrincipale.esegui(onRimuoviCriterio);
        });

        btnInserisci.setOnAction(e -> VistaPrincipale.esegui(onInserisci));
        btnModifica.setOnAction(e -> VistaPrincipale.esegui(onModifica));
        btnElimina.setOnAction(e -> VistaPrincipale.esegui(onElimina));
    }

    private void aggiornaSuggerimentoRicerca() {
        String criterio = getCriterioRicerca();
        if (CRITERIO_NOME.equals(criterio)) {
            campoRicerca.setPromptText("Nome anche parziale...");
        } else if (CRITERIO_EMAIL.equals(criterio)) {
            campoRicerca.setPromptText("E-mail anche parziale...");
        } else {
            campoRicerca.setPromptText("Cognome anche parziale...");
        }
    }
    
    /**
     * @brief Aggiorna la tabella visualizzando l'elenco dei docenti fornito (`FI9`, `IU11`).
     *
     * @param[in] docenti Lista ordinata di `Docente` da mostrare in tabella.
     * @pre `docenti != null`
     */
    public void mostraDocenti(List<Docente> docenti) {
        Objects.requireNonNull(docenti, "La lista dei docenti non può essere nulla.");
        datiTabella.setAll(docenti);
        if (docenti.isEmpty()) {
            etichettaPlaceholder.setText(getTestoRicerca().isEmpty() ? MSG_ARCHIVIO_VUOTO : MSG_NESSUN_RISULTATO);
        }
        etichettaConteggio.setText("Docenti visualizzati: " + docenti.size());
    }

    /**
    * @brief Restituisce il criterio di ricerca selezionato
    *        per i docenti (`FI10`, `IU12`).
    *
    * @return Nome del criterio scelto
    *         (cognome, nome o e-mail istituzionale).
    */
    public String getCriterioRicerca() {
       String valore = comboCriterio.getValue();
       return valore != null ? valore : CRITERIO_COGNOME;
    }    

    /**
     * @brief Restituisce il testo inserito nella barra di ricerca docenti (`IU12`).
     *
     * @return Valore testuale da ricercare.
     */
    public String getTestoRicerca() {
        String testo = campoRicerca.getText();
        return testo != null ? testo.trim() : "";
    }

    /**
     * @brief Restituisce il docente selezionato nella tabella, oppure `null` (`IU9`, `IU10`).
     *
     * @return Istanza di `Docente` selezionata oppure `null`.
     */
    public Docente getDocenteSelezionato() {
        return tabellaDocenti.getSelectionModel().getSelectedItem();
    }

    /**
     * @brief Mostra un messaggio informativo di conferma operazione (`IU21.3`).
     *
     * @param[in] messaggio Testo del messaggio informativo.
     */
    public void mostraMessaggio(String messaggio) {
        VistaPrincipale.mostraInformazione(radice, messaggio);
    }

    /**
     * @brief Mostra un messaggio di errore relativo alle operazioni sui docenti (`NF9.2`).
     *
     * @param[in] messaggio Descrizione dell'errore.
     */
    public void mostraErrore(String messaggio) {
        VistaPrincipale.mostraErroreDialogo(radice, messaggio);
    }

    /**
     * @brief Chiede conferma esplicita prima dell'eliminazione di un docente (`IU10`).
     *
     * @param[in] messaggio Messaggio con cognome, nome ed e-mail del docente da eliminare.
     * @return `true` se confermato, `false` se annullato.
     */
    public boolean chiediConferma(String messaggio) {
        return VistaPrincipale.chiediConfermaEliminazione(radice, "Conferma eliminazione", messaggio);
    }

    /**
     * @brief Registra la callback per la ricerca docenti (`IU12`).
     *
     * @param[in] azione Callback `Runnable` eseguita alla ricerca.
     */
    public void setOnCerca(Runnable azione) {
        this.onCerca = azione;
    }

    /**
     * @brief Registra la callback per azzerare il criterio di ricerca docenti (`IU12`).
     *
     * @param[in] azione Callback `Runnable` eseguita al ripristino dell'elenco completo.
     */
    public void setOnRimuoviCriterio(Runnable azione) {
        this.onRimuoviCriterio = azione;
    }

    /**
     * @brief Registra la callback per avviare l'inserimento di un nuovo docente (`IU8`).
     *
     * @param[in] azione Callback `Runnable` eseguita alla richiesta di inserimento.
     */
    public void setOnInserisci(Runnable azione) {
        this.onInserisci = azione;
    }

    /**
     * @brief Registra la callback per avviare la modifica del docente selezionato (`IU9`).
     *
     * @param[in] azione Callback `Runnable` eseguita alla richiesta di modifica.
     */
    public void setOnModifica(Runnable azione) {
        this.onModifica = azione;
    }

    /**
     * @brief Registra la callback per avviare l'eliminazione del docente selezionato (`IU10`).
     *
     * @param[in] azione Callback `Runnable` eseguita alla richiesta di eliminazione.
     */
    public void setOnElimina(Runnable azione) {
        this.onElimina = azione;
    }

    /**
     * @brief Ripristina la selezione della riga corrispondente all'`UUID` indicato (`IU2`).
     *
     * @param[in] id Identificativo `UUID` del docente da riselezionare oppure `null`.
     */
    public void ripristinaSelezione(UUID id) {
        if (id == null) {
            tabellaDocenti.getSelectionModel().clearSelection();
            return;
        }
        for (int i = 0; i < datiTabella.size(); i++) {
            if (id.equals(datiTabella.get(i).getId())) {
                tabellaDocenti.getSelectionModel().select(i);
                tabellaDocenti.scrollTo(i);
                return;
            }
        }
        tabellaDocenti.getSelectionModel().clearSelection();
    }
}