/**
 * @file VistaAule.java
 * @brief Vista dell'area funzionale dedicata alla gestione delle aule (`IU3`-`IU7`).
 * @author Andrea Sabatino Ripa
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Aula;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Objects;
import javafx.beans.property.SimpleIntegerProperty;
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
 * @class VistaAule
 * @brief Espone la tabella delle aule, i controlli di ricerca e le callback di azione verso `ControllerAule`.
 *
 * Non accede direttamente ad `Archivio` ne ai controller, preservando la separazione MVC (`Separation of Concerns`).
 */
public class VistaAule {
    
    private static final String FXML_FILE = "VistaAule.fxml";
    
    private static final String CRITERIO_NOME = "Nome";
    private static final String CRITERIO_CODICE = "Codice";
    private static final String CRITERIO_CAPIENZA = "Capienza minima";
    
    private static final String MSG_ARCHIVIO_VUOTO = "Nessuna aula presente in archivio.";
    private static final String MSG_NESSUN_RISULTATO = "Nessuna aula soddisfa il criterio di ricerca.";
    
    private final Parent radice;
    // Lista "osservabile" collegata alla tabella: quando cambia, la tabella si aggiorna da sola.
    private final ObservableList<Aula> datiTabella;
    // Etichetta mostrata al centro della tabella vuota.
    private final Label etichettaPlaceholder;
    
     @FXML private ComboBox<String> comboCriterio;
    @FXML private TextField campoRicerca;
    @FXML private Button btnCerca;
    @FXML private Button btnRimuoviCriterio;
    @FXML private TableView<Aula> tabellaAule;
    @FXML private TableColumn<Aula, String> colCodice;
    @FXML private TableColumn<Aula, String> colNome;
    @FXML private TableColumn<Aula, String> colEdificio;
    @FXML private TableColumn<Aula, Integer> colPiano;
    @FXML private TableColumn<Aula, Integer> colCapienza;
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
     * @brief Costruisce e inizializza la vista grafica per l'area Aule.
     */
    public VistaAule() {
        this.datiTabella = FXCollections.observableArrayList();
        this.etichettaPlaceholder = new Label(MSG_ARCHIVIO_VUOTO);

        // Carica il layout da VistaAule.fxml usando questo oggetto come controller.
        URL risorsa = getClass().getResource(FXML_FILE);
        if (risorsa == null) {
            throw new IllegalStateException("File FXML non trovato: " + FXML_FILE);
        }
        FXMLLoader loader = new FXMLLoader(risorsa);
        loader.setController(this);
        
        Parent caricata;
        try {
            caricata = loader.load();
        } catch (IOException ex) {
            throw new IllegalStateException("Impossibile caricare " + FXML_FILE, ex);
        }
       
        this.radice = caricata;

        comboCriterio.getItems().setAll(CRITERIO_NOME, CRITERIO_CODICE, CRITERIO_CAPIENZA);
        comboCriterio.setValue(CRITERIO_NOME);

        // 4) Tabella delle aule (IU6): collegata alla lista osservabile, selezione singola.
        tabellaAule.setItems(datiTabella);
        tabellaAule.setPlaceholder(etichettaPlaceholder);
        tabellaAule.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        // Per ogni colonna: quale dato dell'Aula mostrare (c.getValue() = Aula della riga).
        colCodice.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodice()));
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colEdificio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEdificio()));
        colPiano.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getPiano()).asObject());
        colCapienza.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCapienza()).asObject());

        // Modifica ed Elimina attivi solo se c'è un'aula selezionata.
        tabellaAule.getSelectionModel().selectedItemProperty().addListener((obs, vecchia, nuova) -> {
            boolean nessunaSelezione = (nuova == null);
            btnModifica.setDisable(nessunaSelezione);
            btnElimina.setDisable(nessunaSelezione);
        });

        // 5) Pulsanti: eseguono l'azione registrata da ControllerAule.
        campoRicerca.setOnAction(e -> VistaPrincipale.esegui(onCerca));
        btnCerca.setOnAction(e -> VistaPrincipale.esegui(onCerca));
        btnRimuoviCriterio.setOnAction(e -> {
            campoRicerca.clear();
            comboCriterio.setValue(CRITERIO_NOME);
            VistaPrincipale.esegui(onRimuoviCriterio);
        });
        btnInserisci.setOnAction(e -> VistaPrincipale.esegui(onInserisci));
        btnModifica.setOnAction(e -> VistaPrincipale.esegui(onModifica));
        btnElimina.setOnAction(e -> VistaPrincipale.esegui(onElimina));
    }
    
    Parent getRadice() {
        return radice;
    }
    
    
    /**
     * @brief Aggiorna la tabella mostrando l'elenco delle aule fornito (`FI4`, `IU6`).
     *
     * Se la lista e vuota, mostra il messaggio informativo previsto in assenza di risultati.
     *
     * @param[in] aule Lista ordinata di `Aula` da visualizzare.
     * @pre `aule != null`
     */
    public void mostraAule(List<Aula> aule) {
        // @pre aule != null: se è null si ferma subito con un messaggio chiaro.
        Objects.requireNonNull(aule, "La lista delle aule non puo essere nulla.");
        // Sostituisce il contenuto della lista osservabile: la tabella si aggiorna da sola.
        datiTabella.setAll(aule);
        // FI4 / FI5: tabella vuota -> messaggio informativo diverso a seconda del caso.
        if (aule.isEmpty()) {
            etichettaPlaceholder.setText(getTestoRicerca().isEmpty() ? MSG_ARCHIVIO_VUOTO : MSG_NESSUN_RISULTATO);
        }
        etichettaConteggio.setText("Aule visualizzate: " + aule.size());
    }

    /**
     * @brief Restituisce il criterio di ricerca attualmente selezionato (`FI5`, `IU7`).
     *
     * @return Nome del criterio selezionato (es. nome, codice o capienza minima).
     */
    public String getCriterioRicerca() {
        String valore = comboCriterio.getValue();
        // Se per qualche motivo non c'è una voce selezionata, si usa il criterio predefinito.
        return valore != null ? valore : CRITERIO_NOME;
    }

    /**
     * @brief Restituisce il testo inserito dall'Addetto nel campo di ricerca aule (`IU7`).
     *
     * @return Stringa inserita nel filtro di ricerca.
     */
    public String getTestoRicerca() {
        String testo = campoRicerca.getText();
        // Toglie gli spazi all'inizio e alla fine; mai null.
        return testo != null ? testo.trim() : "";
    }

    /**
     * @brief Restituisce l'aula attualmente selezionata nella tabella, se presente (`IU4`, `IU5`).
     *
     * @return L'oggetto `Aula` selezionato oppure `null` se nessuna riga e selezionata.
     */
    public Aula getAulaSelezionata() {
        return tabellaAule.getSelectionModel().getSelectedItem();
    }

    /**
     * @brief Mostra un messaggio informativo di conferma o stato all'Addetto (`IU21.3`, `NF9.1`).
     *
     * @param[in] messaggio Testo del messaggio da visualizzare.
     */
    public void mostraMessaggio(String messaggio) {
        // Helper condiviso di VistaPrincipale: finestrella "Informazione" con pulsante OK.
        VistaPrincipale.mostraInformazione(radice, messaggio);
    }

    /**
     * @brief Mostra un messaggio di errore chiaro e comprensibile in italiano (`NF9.2`).
     *
     * @param[in] messaggio Testo dell'errore da visualizzare.
     */
    public void mostraErrore(String messaggio) {
        // Helper condiviso di VistaPrincipale: finestrella "Errore" con pulsante OK.
        VistaPrincipale.mostraErroreDialogo(radice, messaggio);
    }

    /**
     * @brief Chiede conferma esplicita all'Addetto prima di eseguire una cancellazione (`IU5`).
     *
     * @param[in] messaggio Testo descrittivo con codice e nome dell'aula da eliminare.
     * @return `true` se l'Addetto conferma, `false` se annulla.
     */
    public boolean chiediConferma(String messaggio) {
        // Helper condiviso di VistaPrincipale: pulsanti "Annulla" ed "Elimina"; true solo se "Elimina".
        return VistaPrincipale.chiediConfermaEliminazione(radice, "Conferma eliminazione", messaggio);
    }

    /**
     * @brief Registra l'azione da eseguire al click sul comando di ricerca aule (`IU7`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerAule`.
     */
    public void setOnCerca(Runnable azione) {
        // Si limita a memorizzare l'azione: verrà eseguita al click su "Cerca".
        this.onCerca = azione;
    }

    /**
     * @brief Registra l'azione per rimuovere il criterio di ricerca e ripristinare l'elenco completo (`IU7`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerAule`.
     */
    public void setOnRimuoviCriterio(Runnable azione) {
        this.onRimuoviCriterio = azione;
    }

    /**
     * @brief Registra l'azione da eseguire per avviare l'inserimento di una nuova aula (`IU3`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerAule`.
     */
    public void setOnInserisci(Runnable azione) {
        this.onInserisci = azione;
    }

    /**
     * @brief Registra l'azione da eseguire per avviare la modifica dell'aula selezionata (`IU4`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerAule`.
     */
    public void setOnModifica(Runnable azione) {
        this.onModifica = azione;
    }

    /**
     * @brief Registra l'azione da eseguire per avviare l'eliminazione dell'aula selezionata (`IU5`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerAule`.
     */
    public void setOnElimina(Runnable azione) {
        this.onElimina = azione;
    }

    /**
     * @brief Ripristina la selezione sulla riga corrispondente a `codice`, se presente in tabella (`IU2`).
     *
     * @param[in] codice Codice identificativo dell'aula da riselezionare oppure `null`.
     */
    public void ripristinaSelezione(String codice) {
        // Nessun codice: nessuna riga selezionata.
        if (codice == null) {
            tabellaAule.getSelectionModel().clearSelection();
            return;
        }
        // Cerca la riga con quel codice. equalsIgnoreCase perché il codice è univoco
        // senza distinzione tra maiuscole e minuscole (ED1.1).
        for (int i = 0; i < datiTabella.size(); i++) {
            if (codice.equalsIgnoreCase(datiTabella.get(i).getCodice())) {
                tabellaAule.getSelectionModel().select(i);
                tabellaAule.scrollTo(i);   // porta la riga in vista se la tabella è lunga
                return;
            }
        }
        // L'aula non è più in elenco (es. eliminata o esclusa dalla ricerca): niente selezione.
        tabellaAule.getSelectionModel().clearSelection();
    }

    
}
