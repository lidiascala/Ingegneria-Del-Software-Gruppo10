/**
 * @file VistaPrenotazioni.java
 * @brief Vista dell'area funzionale dedicata a prenotazioni e verifica disponibilita (`IU13`, `IU17`-`IU20`).
 * @author Andrea Sabatino Ripa
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Aula;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Docente;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Prenotazione;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.TipoAttivita;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import javafx.beans.value.ChangeListener;

/**
 * @class VistaPrenotazioni
 * @brief Espone la tabella delle prenotazioni con filtri, la ricerca di aule disponibili (`FI11`)
 *        e le azioni di inserimento, modifica e cancellazione verso `ControllerPrenotazioni`.
 */
public class VistaPrenotazioni {

    private static final String FXML_FILE = "VistaPrenotazioni.fxml";
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter PARSER_ORA =
            FORMATO_ORA.withResolverStyle(ResolverStyle.STRICT);
    private static final String STILE_CAMPO_NORMALE = "-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; -fx-border-radius: 6;";
    private static final String STILE_BORDO_ERRORE = "-fx-background-color: #ffffff; -fx-border-color: #dc2626; -fx-border-radius: 6;";

    private static final String MSG_NESSUNA_PRENOTAZIONE = "Nessuna prenotazione presente in archivio.";
    private static final String MSG_NESSUNA_PRENOTAZIONE_FILTRO = "Nessuna prenotazione corrisponde ai filtri selezionati.";
    private static final String MSG_DISPONIBILITA_INIZIALE = "Inserisci data e fascia oraria e clicca Cerca.";
    private static final String MSG_NESSUNA_AULA_DISPONIBILE = "Nessuna aula disponibile per i parametri inseriti.";

    private final Parent radice;
    private final ObservableList<Prenotazione> datiPrenotazioni;
    private final ObservableList<Aula> datiDisponibili;
    private final Label placeholderPrenotazioni;
    private final Label placeholderDisponibili;

    @FXML private ComboBox<Aula> comboFiltroAula;
    @FXML private ComboBox<Docente> comboFiltroDocente;
    @FXML private Button btnFiltra;
    @FXML private Button btnRimuoviFiltri;
    @FXML private TableView<Prenotazione> tabellaPrenotazioni;
    @FXML private TableColumn<Prenotazione, String> colData;
    @FXML private TableColumn<Prenotazione, String> colInizio;
    @FXML private TableColumn<Prenotazione, String> colFine;
    @FXML private TableColumn<Prenotazione, String> colAula;
    @FXML private TableColumn<Prenotazione, String> colDocente;
    @FXML private TableColumn<Prenotazione, String> colTipo;
    @FXML private TableColumn<Prenotazione, String> colAttivita;
    @FXML private TableColumn<Prenotazione, Integer> colPartecipanti;
    @FXML private TableColumn<Prenotazione, String> colTermineSerie;
    @FXML private Button btnInserisci;
    @FXML private Button btnModifica;
    @FXML private Button btnElimina;
    @FXML private Label etichettaConteggio;

    @FXML private DatePicker pickerDataRicerca;
    @FXML private TextField campoInizioRicerca;
    @FXML private TextField campoFineRicerca;
    @FXML private TextField campoCapienzaRicerca;
    @FXML private Button btnCercaDisponibili;
    @FXML private Button btnPrenotaDisponibile;
    @FXML private Label errData;
    @FXML private Label errInizio;
    @FXML private Label errFine;
    @FXML private Label errCapienza;
    @FXML private Label errGenerico;
    @FXML private TableView<Aula> tabellaDisponibili;
    @FXML private TableColumn<Aula, String> colDispCodice;
    @FXML private TableColumn<Aula, String> colDispNome;
    @FXML private TableColumn<Aula, String> colDispEdificio;
    @FXML private TableColumn<Aula, Integer> colDispCapienza;

    private Runnable onFiltra;
    private Runnable onRimuoviFiltri;
    private Runnable onCercaDisponibili;
    private Runnable onPrenotaDaDisponibilita;
    private Runnable onInserisci;
    private Runnable onModifica;
    private Runnable onCancella;

    /**
     * @brief Costruisce e inizializza la vista grafica per l'area Prenotazioni caricando `VistaPrenotazioni.fxml`.
     */
    public VistaPrenotazioni() {
        this.datiPrenotazioni = FXCollections.observableArrayList();
        this.datiDisponibili = FXCollections.observableArrayList();
        this.placeholderPrenotazioni = new Label(MSG_NESSUNA_PRENOTAZIONE);
        this.placeholderDisponibili = new Label(MSG_DISPONIBILITA_INIZIALE);
        this.radice = caricaFxml();
        configuraFiltriECampi();
        configuraTabelle();
        configuraEventi();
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

    private void configuraFiltriECampi() {
        Function<Aula, String> fmtAula = a -> a.getCodice() + " - " + a.getNome();
        comboFiltroAula.setCellFactory(lv -> creaCellaFiltro("Tutte le aule", fmtAula));
        comboFiltroAula.setButtonCell(creaCellaFiltro("Tutte le aule", fmtAula));
        comboFiltroAula.getItems().setAll((Aula) null);

        Function<Docente, String> fmtDocente = d -> d.getCognome() + " " + d.getNome();
        comboFiltroDocente.setCellFactory(lv -> creaCellaFiltro("Tutti i docenti", fmtDocente));
        comboFiltroDocente.setButtonCell(creaCellaFiltro("Tutti i docenti", fmtDocente));
        comboFiltroDocente.getItems().setAll((Docente) null);

        pickerDataRicerca.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate data) {
                return data != null ? data.format(FORMATO_DATA) : "";
            }

            @Override
            public LocalDate fromString(String testo) {
                return parseData(testo);
            }
        });
    }

    private <T> ListCell<T> creaCellaFiltro(String testoVuoto, Function<T, String> formattatore) {
        return new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? testoVuoto : formattatore.apply(item));
            }
        };
    }

    private void configuraTabelle() {
        tabellaPrenotazioni.setItems(datiPrenotazioni);
        tabellaPrenotazioni.setPlaceholder(placeholderPrenotazioni);
        tabellaPrenotazioni.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        colData.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getData().format(FORMATO_DATA)));
        colInizio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOraInizio().format(FORMATO_ORA)));
        colFine.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOraFine().format(FORMATO_ORA)));
        colAula.setCellValueFactory(c -> {
            Aula a = c.getValue().getAula();
            return new SimpleStringProperty(a.getCodice() + " - " + a.getNome());
        });
        colDocente.setCellValueFactory(c -> {
            Docente d = c.getValue().getDocente();
            return new SimpleStringProperty(d.getCognome() + " " + d.getNome());
        });
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(formattaTipo(c.getValue().getTipo())));
        colAttivita.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDenominazione()));
        colPartecipanti.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getPartecipanti()).asObject());
        colTermineSerie.setCellValueFactory(c -> {
            Prenotazione p = c.getValue();
            String testo = (p.isOccorrenza() && p.getDataTermineSerie() != null)
                    ? p.getDataTermineSerie().format(FORMATO_DATA) : "-";
            return new SimpleStringProperty(testo);
        });

        tabellaDisponibili.setItems(datiDisponibili);
        tabellaDisponibili.setPlaceholder(placeholderDisponibili);
        tabellaDisponibili.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        colDispCodice.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodice()));
        colDispNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colDispEdificio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEdificio()));
        colDispCapienza.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCapienza()).asObject());
    }

    private void configuraEventi() {
        tabellaPrenotazioni.getSelectionModel()
                .selectedItemProperty().addListener((obs, vecchia, nuova) -> {
                    boolean nessuna = (nuova == null);
                    btnModifica.setDisable(nessuna);
                    btnElimina.setDisable(nessuna);
                });

        tabellaDisponibili.getSelectionModel()
                .selectedItemProperty().addListener((obs, vecchia, nuova) -> {
                    btnPrenotaDisponibile.setDisable(nuova == null);
                });

        btnFiltra.setOnAction(e ->
                VistaPrincipale.esegui(onFiltra));

        btnRimuoviFiltri.setOnAction(e -> {
            comboFiltroAula.setValue(null);
            comboFiltroDocente.setValue(null);
            VistaPrincipale.esegui(onRimuoviFiltri);
        });

        btnInserisci.setOnAction(e -> VistaPrincipale.esegui(onInserisci));
        btnModifica.setOnAction(e -> VistaPrincipale.esegui(onModifica));
        btnElimina.setOnAction(e -> VistaPrincipale.esegui(onCancella));

        Runnable avviaRicerca = () -> {
            pulisciErroriCampi();

            if (verificaFormatoRicerca()) {
                VistaPrincipale.esegui(onCercaDisponibili);
            }
        };

        btnCercaDisponibili.setOnAction(e -> avviaRicerca.run());
        campoInizioRicerca.setOnAction(e -> avviaRicerca.run());
        campoFineRicerca.setOnAction(e -> avviaRicerca.run());
        campoCapienzaRicerca.setOnAction(e -> avviaRicerca.run());
        btnPrenotaDisponibile.setOnAction(e -> VistaPrincipale.esegui(onPrenotaDaDisponibilita));

        // I risultati sono validi soltanto per i criteri
        // utilizzati nell'ultima ricerca effettuata.
        ChangeListener<String> modificaCriteri = (obs, prima, dopo) -> {
            tabellaDisponibili.getSelectionModel().clearSelection();
            datiDisponibili.clear();
            placeholderDisponibili.setText(MSG_DISPONIBILITA_INIZIALE);
        };

        pickerDataRicerca.getEditor().textProperty().addListener(modificaCriteri);
        campoInizioRicerca.textProperty().addListener(modificaCriteri);
        campoFineRicerca.textProperty().addListener(modificaCriteri);
        campoCapienzaRicerca.textProperty().addListener(modificaCriteri);

        // Rimuove l'errore relativo al campo modificato.
        pickerDataRicerca.getEditor().textProperty().addListener((o, v, n) -> pulisciErrore(pickerDataRicerca, errData));
        campoInizioRicerca.textProperty().addListener((o, v, n) -> pulisciErrore(campoInizioRicerca, errInizio));
        campoFineRicerca.textProperty().addListener((o, v, n) -> pulisciErrore(campoFineRicerca, errFine));
        campoCapienzaRicerca.textProperty().addListener((o, v, n) -> pulisciErrore(campoCapienzaRicerca, errCapienza));
    }

    private boolean verificaFormatoRicerca() {
        boolean valido = true;
        String tData = testoSicuro(pickerDataRicerca.getEditor().getText());
        if (tData.isEmpty() || parseData(tData) == null) {
            mostraErroreCampo("data", tData.isEmpty() ? "Inserisci una data (gg/mm/aaaa)." : "Formato data non valido.");
            valido = false;
        }
        if (!verificaOraRicerca(campoInizioRicerca, "oraInizio", "Inserisci l'ora di inizio.")) {
            valido = false;
        }
        if (!verificaOraRicerca(campoFineRicerca, "oraFine", "Inserisci l'ora di fine.")) {
            valido = false;
        }
        String tCap = testoSicuro(campoCapienzaRicerca.getText());
        if (!tCap.isEmpty()) {
            Integer minima = getCapienzaMinimaRicerca();
            if (minima == null || minima < 1) {
                mostraErroreCampo("capienzaMinima", "Inserisci un intero >= 1.");
                valido = false;
            }
        }
        return valido;
    }

    /** @brief Applica lo stesso controllo agli orari di inizio e fine della ricerca. */
    private boolean verificaOraRicerca(TextField campo, String chiave, String richiesta) {
        String testo = testoSicuro(campo.getText());
        if (parseOra(testo) != null) {
            return true;
        }
        mostraErroreCampo(chiave, testo.isEmpty() ? richiesta : "Formato ora non valido (HH:mm).");
        return false;
    }

    private void pulisciErroriCampi() {
        pulisciErrore(pickerDataRicerca, errData);
        pulisciErrore(campoInizioRicerca, errInizio);
        pulisciErrore(campoFineRicerca, errFine);
        pulisciErrore(campoCapienzaRicerca, errCapienza);
        errGenerico.setText("");
    }

    private void pulisciErrore(Control controllo, Label etichetta) {
        controllo.setStyle(controllo instanceof TextField ? STILE_CAMPO_NORMALE : "");
        etichetta.setText("");
    }

    private String testoSicuro(String testo) {
        return testo != null ? testo.trim() : "";
    }

    private LocalDate parseData(String testo) {
        String pulito = testoSicuro(testo);
        if (pulito.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(pulito, FORMATO_DATA);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private LocalTime parseOra(String testo) {
        String pulito = testoSicuro(testo);
        if (pulito.isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(pulito, PARSER_ORA);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private String formattaTipo(TipoAttivita tipo) {
        if (tipo == null) {
            return "";
        }
        switch (tipo) {
            case LEZIONE: return "Lezione";
            case ESAME: return "Esame";
            case SEMINARIO: return "Seminario";
            case ALTRO: return "Altro";
            default: return tipo.name();
        }
    }

    /**
     * @brief Aggiorna la tabella principale mostrando le prenotazioni ordinate (`FI14`, `IU17`).
     *
     * @param[in] prenotazioni Lista di `Prenotazione` da visualizzare.
     * @pre `prenotazioni != null`
     */
    public void mostraPrenotazioni(List<Prenotazione> prenotazioni) {
        Objects.requireNonNull(prenotazioni, "La lista delle prenotazioni non può essere nulla.");
        datiPrenotazioni.setAll(prenotazioni);
        if (prenotazioni.isEmpty()) {
            boolean filtroAttivo = (getFiltroAula() != null || getFiltroDocente() != null);
            placeholderPrenotazioni.setText(filtroAttivo ? MSG_NESSUNA_PRENOTAZIONE_FILTRO : MSG_NESSUNA_PRENOTAZIONE);
        }
        etichettaConteggio.setText("Prenotazioni visualizzate: " + prenotazioni.size());
    }

    /**
     * @brief Aggiorna il pannello della ricerca disponibilita con le aule libere trovate (`FI11`, `IU13`).
     *
     * @param[in] aule Lista delle aule disponibili ordinate per codice.
     * @pre `aule != null`
     */
    public void mostraAuleDisponibili(List<Aula> aule) {
        Objects.requireNonNull(aule, "La lista delle aule disponibili non può essere nulla.");
        datiDisponibili.setAll(aule);
        if (aule.isEmpty()) {
            placeholderDisponibili.setText(MSG_NESSUNA_AULA_DISPONIBILE);
        }
    }

    /**
     * @brief Popola le liste di selezione dei filtri per aula e docente (`IU18`).
     *
     * @param[in] aule Elenco aggiornato delle aule disponibili per il filtro.
     * @param[in] docenti Elenco aggiornato dei docenti disponibili per il filtro.
     */
    public void setElenchiFiltri(List<Aula> aule, List<Docente> docenti) {
        Objects.requireNonNull(aule, "La lista delle aule per i filtri non può essere nulla.");
        Objects.requireNonNull(docenti, "La lista dei docenti per i filtri non può essere nulla.");

        Aula aulaPrec = getFiltroAula();
        Docente docentePrec = getFiltroDocente();

        comboFiltroAula.getItems().clear();
        comboFiltroAula.getItems().add(null);
        comboFiltroAula.getItems().addAll(aule);

        comboFiltroDocente.getItems().clear();
        comboFiltroDocente.getItems().add(null);
        comboFiltroDocente.getItems().addAll(docenti);

        ripristinaFiltri(aulaPrec, docentePrec);
    }

    /**
     * @brief Restituisce l'aula attualmente selezionata nel filtro prenotazioni, se presente (`IU18`).
     *
     * @return L'`Aula` selezionata nel filtro oppure `null`.
     */
    public Aula getFiltroAula() {
        return comboFiltroAula.getValue();
    }

    /**
     * @brief Restituisce il docente attualmente selezionato nel filtro prenotazioni, se presente (`IU18`).
     *
     * @return Il `Docente` selezionato nel filtro oppure `null`.
     */
    public Docente getFiltroDocente() {
        return comboFiltroDocente.getValue();
    }

    /**
     * @brief Restituisce la data inserita per la ricerca delle aule disponibili (`IU13`).
     *
     * @return La `LocalDate` inserita dall'Addetto.
     */
    public LocalDate getDataRicerca() {
        String testoEditor = pickerDataRicerca.getEditor().getText();
        return parseData(testoEditor);
    }

    /**
     * @brief Restituisce l'orario di inizio inserito per la ricerca delle aule disponibili (`IU13`).
     *
     * @return L'orario di inizio (`LocalTime`).
     */
    public LocalTime getInizioRicerca() {
        return parseOra(campoInizioRicerca.getText());
    }

    /**
     * @brief Restituisce l'orario di fine inserito per la ricerca delle aule disponibili (`IU13`).
     *
     * @return L'orario di fine (`LocalTime`).
     */
    public LocalTime getFineRicerca() {
        return parseOra(campoFineRicerca.getText());
    }

    /**
     * @brief Restituisce l'eventuale capienza minima inserita per la ricerca disponibilita (`IU13`).
     *
     * @return Un `Integer` con la capienza minima oppure `null` se il campo e vuoto.
     */
    public Integer getCapienzaMinimaRicerca() {
        String testo = testoSicuro(campoCapienzaRicerca.getText());
        if (testo.isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(testo);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * @brief Restituisce la prenotazione selezionata nella tabella principale, se presente (`IU19`, `IU20`).
     *
     * @return La `Prenotazione` selezionata oppure `null`.
     */
    public Prenotazione getPrenotazioneSelezionata() {
        return tabellaPrenotazioni.getSelectionModel().getSelectedItem();
    }

    /**
     * @brief Restituisce l'aula selezionata nei risultati di disponibilita per avviare una prenotazione (`IU13.1`).
     *
     * @return L'`Aula` selezionata nell'elenco disponibilita oppure `null`.
     */
    public Aula getAulaDisponibileSelezionata() {
        return tabellaDisponibili.getSelectionModel().getSelectedItem();
    }

    /**
     * @brief Chiede conferma semplice per la cancellazione di una prenotazione singola o gia iniziata (`FI16`, `IU19`).
     *
     * @param[in] messaggio Testo riepilogativo della prenotazione da cancellare.
     * @return `true` se l'Addetto conferma la cancellazione, `false` altrimenti.
     */
    public boolean chiediConferma(String messaggio) {
        return VistaPrincipale.chiediConfermaEliminazione(radice, "Conferma cancellazione", messaggio);
    }

    /**
     * @brief Chiede all'Addetto se cancellare solo l'occorrenza selezionata o questa e le successive (`FI17`, `IU19.1`).
     *
     * @param[in] messaggio Descrizione dell'occorrenza selezionata.
     * @param[in] totaleDaCancellare Numero totale di occorrenze che verrebbero rimosse scegliendo la serie (`>= 1`).
     * @return Valore `SceltaCancellazione` scelto dall'Addetto.
     */
    public SceltaCancellazione chiediTipoCancellazioneSerie(String messaggio, int totaleDaCancellare) {
        String testo = messaggio
                + "\n\nScegli come procedere:\n"
                + "- Solo questa occorrenza (1 prenotazione)\n"
                + "- Questa occorrenza e le successive (" + totaleDaCancellare + " prenotazioni)";

        Alert alert = VistaPrincipale.creaAlert(radice, Alert.AlertType.CONFIRMATION, "Cancellazione serie ricorrente", testo);
        ButtonType tipoAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType tipoSoloQuesta = new ButtonType("Solo questa occorrenza", ButtonBar.ButtonData.OTHER);
        ButtonType tipoSerie = new ButtonType(
                "Questa e successive (" + totaleDaCancellare + ")", ButtonBar.ButtonData.OK_DONE
        );
        alert.getButtonTypes().setAll(tipoAnnulla, tipoSoloQuesta, tipoSerie);

        VistaPrincipale.configuraTastieraConferma(alert, tipoAnnulla, tipoSoloQuesta, tipoSerie);

        Optional<ButtonType> scelta = alert.showAndWait();
        if (!scelta.isPresent() || scelta.get() == tipoAnnulla) {
            return SceltaCancellazione.ANNULLA;
        }
        return scelta.get() == tipoSoloQuesta
                ? SceltaCancellazione.SOLO_OCCORRENZA
                : SceltaCancellazione.OCCORRENZA_E_SUCCESSIVE;
    }

    /**
     * @brief Mostra un messaggio informativo di conferma dell'operazione (`IU21.3`).
     *
     * @param[in] messaggio Testo del messaggio informativo.
     */
    public void mostraMessaggio(String messaggio) {
        VistaPrincipale.mostraInformazione(radice, messaggio);
    }

    /**
     * @brief Mostra un messaggio di errore relativo alle operazioni di area (`NF9.2`).
     *
     * @param[in] messaggio Descrizione dell'errore.
     */
    public void mostraErrore(String messaggio) {
        VistaPrincipale.mostraErroreDialogo(radice, messaggio);
    }

    /**
     * @brief Registra la callback per applicare i filtri per aula/docente (`IU18`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerPrenotazioni`.
     */
    public void setOnFiltra(Runnable azione) {
        this.onFiltra = azione;
    }

    /**
     * @brief Registra la callback per azzerare i filtri attivi (`IU18`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerPrenotazioni`.
     */
    public void setOnRimuoviFiltri(Runnable azione) {
        this.onRimuoviFiltri = azione;
    }

    /**
     * @brief Registra la callback per avviare la ricerca delle aule disponibili (`IU13`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerPrenotazioni`.
     */
    public void setOnCercaDisponibili(Runnable azione) {
        this.onCercaDisponibili = azione;
    }

    /**
     * @brief Registra la callback per aprire il form precompilato dall'elenco aule disponibili (`IU13.1`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerPrenotazioni`.
     */
    public void setOnPrenotaDaDisponibilita(Runnable azione) {
        this.onPrenotaDaDisponibilita = azione;
    }

    /**
     * @brief Registra la callback per avviare un nuovo inserimento di prenotazione (`IU14`, `IU15`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerPrenotazioni`.
     */
    public void setOnInserisci(Runnable azione) {
        this.onInserisci = azione;
    }

    /**
     * @brief Registra la callback per modificare la prenotazione futura selezionata (`IU20`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerPrenotazioni`.
     */
    public void setOnModifica(Runnable azione) {
        this.onModifica = azione;
    }

    /**
     * @brief Registra la callback per cancellare la prenotazione selezionata (`IU19`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerPrenotazioni`.
     */
    public void setOnCancella(Runnable azione) {
        this.onCancella = azione;
    }

    /**
     * @brief Ripristina la selezione sulla riga corrispondente all'`UUID` indicato (`IU2`).
     *
     * @param[in] id Identificativo `UUID` della prenotazione oppure `null`.
     */
    public void ripristinaSelezione(UUID id) {
        if (id == null) {
            tabellaPrenotazioni.getSelectionModel().clearSelection();
            return;
        }
        for (int i = 0; i < datiPrenotazioni.size(); i++) {
            if (id.equals(datiPrenotazioni.get(i).getId())) {
                tabellaPrenotazioni.getSelectionModel().select(i);
                tabellaPrenotazioni.scrollTo(i);
                return;
            }
        }
        tabellaPrenotazioni.getSelectionModel().clearSelection();
    }

    /**
     * @brief Ripristina i valori selezionati nei filtri aula e docente al ritorno nell'area (`IU2`).
     *
     * @param[in] aula Aula precedentemente impostata come filtro oppure `null`.
     * @param[in] docente Docente precedentemente impostato come filtro oppure `null`.
     */
    public void ripristinaFiltri(Aula aula, Docente docente) {
        Aula aulaTrovata = null;
        if (aula != null) {
            for (Aula candidata : comboFiltroAula.getItems()) {
                if (candidata != null && candidata.getCodice().equalsIgnoreCase(aula.getCodice())) {
                    aulaTrovata = candidata;
                    break;
                }
            }
        }
        comboFiltroAula.setValue(aulaTrovata);

        Docente docenteTrovato = null;
        if (docente != null) {
            for (Docente candidato : comboFiltroDocente.getItems()) {
                if (candidato != null && candidato.getId().equals(docente.getId())) {
                    docenteTrovato = candidato;
                    break;
                }
            }
        }
        comboFiltroDocente.setValue(docenteTrovato);
    }

    /**
     * @brief Evidenzia un errore di validazione accanto a un campo specifico della ricerca disponibilita (`IU21.2`).
     *
     * @param[in] campo Nome del campo interessato.
     * @param[in] messaggio Testo del messaggio di errore (`NF9.2`).
     */
    public void mostraErroreCampo(String campo, String messaggio) {
        String testo = messaggio != null ? messaggio : "";
        if (campo == null) {
            errGenerico.setText(testo);
            return;
        }

        switch (campo) {
            case "data":
                pickerDataRicerca.setStyle(STILE_BORDO_ERRORE);
                errData.setText(testo);
                break;
            case "oraInizio":
                campoInizioRicerca.setStyle(STILE_BORDO_ERRORE);
                errInizio.setText(testo);
                break;
            case "oraFine":
                campoFineRicerca.setStyle(STILE_BORDO_ERRORE);
                errFine.setText(testo);
                break;
            case "capienzaMinima":
                campoCapienzaRicerca.setStyle(STILE_BORDO_ERRORE);
                errCapienza.setText(testo);
                break;
            default:
                errGenerico.setText(testo);
                break;
        }
    }
}