/**
 * @file FormPrenotazione.java
 * @brief Finestra di dialogo modale per inserimento singolo, ricorrente
 *        e modifica di una prenotazione (`IU14`, `IU15`, `IU20`).
 * @author Manuel Sabato
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.dialoghi;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Aula;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Conflitto;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @class FormPrenotazione
 * @brief Gestisce i campi della prenotazione, la ricorrenza settimanale,
 *        la segnalazione delle date in conflitto (`FI25`) e la validazione
 *        a finestra aperta (`IU21.1`).
 */
public class FormPrenotazione {

    private static final DateTimeFormatter FORMATO_ORA =
            DateTimeFormatter.ofPattern("HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private ComboBox<String> aula;
    @FXML private ComboBox<String> docente;
    @FXML private ComboBox<TipoAttivita> tipo;
    @FXML private TextField denominazione;
    @FXML private TextField partecipanti;
    @FXML private DatePicker data;
    @FXML private TextField oraInizio;
    @FXML private TextField oraFine;
    @FXML private CheckBox ricorrente;
    @FXML private VBox bloccoTermine;
    @FXML private DatePicker dataTermine;
    @FXML private Label notaModifica;
    @FXML private Label dateInConflitto;
    @FXML private Label erroreGenerale;
    @FXML private Button conferma;
    @FXML private Button annulla;

    private final List<Aula> elencoAule;
    private final List<Docente> elencoDocenti;
    private final Map<String, Label> errori = new LinkedHashMap<>();
    private final Stage finestra;

    private BooleanSupplier verifica;
    private boolean confermato;

    /**
     * @brief Costruisce il form in modalità creazione, singola o ricorrente,
     *        con gli elenchi correnti (`IU14`, `IU15`).
     *
     * @param[in] aule Elenco delle aule selezionabili.
     * @param[in] docenti Elenco dei docenti selezionabili.
     * @pre `aule != null && docenti != null`
     */
    public FormPrenotazione(List<Aula> aule, List<Docente> docenti) {
        elencoAule = new ArrayList<>(Objects.requireNonNull(aule));
        elencoDocenti = new ArrayList<>(Objects.requireNonNull(docenti));

        URL risorsa = FormPrenotazione.class.getResource("FormPrenotazione.fxml");
        if (risorsa == null) {
            throw new IllegalStateException(
                    "FormPrenotazione.fxml assente dal package dei dialoghi.");
        }

        FXMLLoader loader = new FXMLLoader(risorsa);
        loader.setController(this);

        Parent radice;
        try {
            radice = loader.load();
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Impossibile caricare FormPrenotazione.fxml.", e);
        }

        finestra = new Stage();
        finestra.initModality(Modality.APPLICATION_MODAL);
        finestra.setTitle("Nuova prenotazione");
        finestra.setScene(new Scene(radice));

        popolaElenchi();
        configuraMessaggi(loader);
        configuraValidazione();

        annulla.setOnAction(evento -> finestra.close());
        conferma.setOnAction(evento -> {
            erroreGenerale.setText("");
            dateInConflitto.setText("");
            if (verifica.getAsBoolean()) {
                confermato = true;
                finestra.close();
            }
        });
    }

    /** @brief Mantiene la corrispondenza tra indici delle scelte e oggetti del Model. */
    private void popolaElenchi() {
        for (Aula elemento : elencoAule) {
            aula.getItems().add(elemento.getCodice() + " · " + elemento.getNome()
                    + " (" + elemento.getCapienza() + " posti)");
        }

        for (Docente elemento : elencoDocenti) {
            docente.getItems().add(elemento.getCognome() + " " + elemento.getNome()
                    + " · " + elemento.getEmail());
        }

        tipo.getItems().setAll(TipoAttivita.values());
    }

    /** @brief Collega le chiavi del controller alle etichette FXML e gestisce la ricorrenza. */
    private void configuraMessaggi(FXMLLoader loader) {
        // Le chiavi sono quelle concordate con Model e Controller.
        String[] campi = {
            "aula", "docente", "tipo", "denominazione", "partecipanti",
            "data", "oraInizio", "oraFine", "dataTermine", "occorrenze"
        };

        for (String campo : campi) {
            Label etichetta = (Label) loader.getNamespace().get("errore_" + campo);
            errori.put(campo, Objects.requireNonNull(
                    etichetta, "Etichetta di errore mancante per " + campo));
        }

        List<Label> messaggi = new ArrayList<>(errori.values());
        Collections.addAll(messaggi, erroreGenerale, dateInConflitto, notaModifica);

        for (Label messaggio : messaggi) {
            messaggio.visibleProperty().bind(messaggio.textProperty().isNotEmpty());
            messaggio.managedProperty().bind(messaggio.visibleProperty());
        }

        bloccoTermine.visibleProperty().bind(ricorrente.selectedProperty());
        bloccoTermine.managedProperty().bind(bloccoTermine.visibleProperty());
        ricorrente.managedProperty().bind(ricorrente.visibleProperty());
    }

    /** @brief Associa ogni controllo ai soli valori da cui dipende (IU21.1). */
    private void configuraValidazione() {
        osserva(() -> errori.get("aula").setText(getAula() == null ? "Seleziona un’aula." : ""),
                aula.getSelectionModel().selectedIndexProperty());
        osserva(() -> errori.get("docente").setText(getDocente() == null ? "Seleziona un docente." : ""),
                docente.getSelectionModel().selectedIndexProperty());
        osserva(() -> errori.get("tipo").setText(getTipo() == null ? "Seleziona il tipo di attività." : ""),
                tipo.valueProperty());
        osserva(() -> errori.get("denominazione").setText(
                getDenominazione().isEmpty() ? "Inserisci il nome dell’attività." : ""),
                denominazione.textProperty());

        osserva(this::validaPartecipanti, partecipanti.textProperty(),
                aula.getSelectionModel().selectedIndexProperty());
        osserva(this::validaDate, data.valueProperty(), ricorrente.selectedProperty(),
                dataTermine.valueProperty());
        osserva(this::validaOrari, oraInizio.textProperty(), oraFine.textProperty(),
                data.valueProperty());
        aggiornaConferma();
    }

    /** @brief Esegue il controllo iniziale e lo ripete quando cambia un valore collegato. */
    private void osserva(Runnable controllo, ObservableValue<?>... valori) {
        controllo.run();
        for (ObservableValue<?> valore : valori) {
            valore.addListener((osservabile, prima, dopo) -> {
                erroreGenerale.setText("");
                dateInConflitto.setText("");
                errori.get("occorrenze").setText("");
                controllo.run();
                aggiornaConferma();
            });
        }
    }

    /** @brief Confronta il numero dei partecipanti con i posti dell'aula scelta. */
    private void validaPartecipanti() {
        Label errore = errori.get("partecipanti");
        Aula scelta = getAula();
        try {
            int numero = getPartecipanti();
            if (numero < 1) {
                errore.setText("Indica almeno un partecipante.");
            } else if (scelta != null && numero > scelta.getCapienza()) {
                errore.setText("L’aula dispone di " + scelta.getCapienza() + " posti.");
            } else {
                errore.setText("");
            }
        } catch (NumberFormatException e) {
            errore.setText("Inserisci un numero intero.");
        }
    }

    /** @brief Controlla il formato HH:mm e l'ordine degli orari. Il Model verifica la fascia configurata. */
    private void validaOrari() {
        String formato = "Inserisci un orario valido in formato HH:mm.";
        LocalTime inizio = null;
        try {
            inizio = getOraInizio();
            errori.get("oraInizio").setText("");
        } catch (DateTimeParseException e) {
            errori.get("oraInizio").setText(formato);
        }

        try {
            LocalTime fine = getOraFine();
            errori.get("oraFine").setText(inizio != null && !fine.isAfter(inizio)
                    ? "La fine deve essere successiva all’inizio." : "");
        } catch (DateTimeParseException e) {
            errori.get("oraFine").setText(formato);
        }
    }

    /** @brief Controlla la data e la durata minima di una serie settimanale. */
    private void validaDate() {
        LocalDate giorno = getData();
        errori.get("data").setText(giorno == null ? "Seleziona una data." : "");

        Label errore = errori.get("dataTermine");
        LocalDate termine = getDataTermine();
        if (!isRicorrente()) {
            errore.setText("");
        } else if (termine == null) {
            errore.setText("Seleziona il termine della serie.");
        } else if (giorno != null && termine.toEpochDay() - giorno.toEpochDay() < 7) {
            errore.setText("Servono almeno sette giorni dalla prima occorrenza.");
        } else {
            errore.setText("");
        }
    }

    /** @brief Abilita la conferma solo con un controller collegato e campi validi. */
    private void aggiornaConferma() {
        boolean erroriPresenti = errori.values().stream().anyMatch(Label::isVisible);
        conferma.setDisable(verifica == null || erroriPresenti);
    }

    /**
     * @brief Costruisce il form in modalità modifica precompilando i dati
     *        della prenotazione (`IU20`).
     *
     * @param[in] aule Elenco delle aule selezionabili.
     * @param[in] docenti Elenco dei docenti selezionabili.
     * @param[in] daModificare Prenotazione futura da modificare.
     * @pre `aule != null && docenti != null && daModificare != null`
     */
    public FormPrenotazione(List<Aula> aule, List<Docente> docenti,
                            Prenotazione daModificare) {
        this(aule, docenti);
        Objects.requireNonNull(daModificare, "La prenotazione è obbligatoria.");

        finestra.setTitle("Modifica prenotazione");
        ricorrente.setVisible(false);

        if (daModificare.isOccorrenza()) {
            notaModifica.setText("La modifica riguarda solo questa occorrenza della serie.");
        }

        precompilaDisponibilita(
                daModificare.getAula(),
                daModificare.getData(),
                daModificare.getOraInizio(),
                daModificare.getOraFine());

        for (int i = 0; i < elencoDocenti.size(); i++) {
            if (elencoDocenti.get(i).getId().equals(daModificare.getDocente().getId())) {
                docente.getSelectionModel().select(i);
                break;
            }
        }

        tipo.setValue(daModificare.getTipo());
        denominazione.setText(daModificare.getDenominazione());
        partecipanti.setText(Integer.toString(daModificare.getPartecipanti()));
    }

    /**
     * @brief Precompila aula, data e fascia oraria a partire da una ricerca
     *        di disponibilità (`IU13.1`).
     *
     * @param[in] aula Aula disponibile selezionata.
     * @param[in] data Data della ricerca.
     * @param[in] inizio Orario di inizio cercato.
     * @param[in] fine Orario di fine cercato.
     */
    public void precompilaDisponibilita(Aula aula, LocalDate data,
                                        LocalTime inizio, LocalTime fine) {
        this.aula.getSelectionModel().clearSelection();

        for (int i = 0; i < elencoAule.size(); i++) {
            if (elencoAule.get(i).getCodice().equalsIgnoreCase(aula.getCodice())) {
                this.aula.getSelectionModel().select(i);
                break;
            }
        }

        this.data.setValue(data);
        oraInizio.setText(FORMATO_ORA.format(inizio));
        oraFine.setText(FORMATO_ORA.format(fine));
    }

    /**
     * @brief Mostra il dialogo modale fino alla conferma o all'annullamento.
     * @return `true` dopo una conferma valida, `false` in caso di annullamento.
     */
    public boolean mostra() {
        confermato = false;
        erroreGenerale.setText("");
        dateInConflitto.setText("");

        finestra.showAndWait();
        return confermato;
    }

    /**
     * @brief Registra la verifica del controller prima della chiusura (`IU14`, `IU16`).
     * @param[in] verifica Callback che restituisce `true` se il form può chiudersi.
     */
    public void setOnConferma(BooleanSupplier verifica) {
        this.verifica = Objects.requireNonNull(verifica);
        aggiornaConferma();
    }

    /**
     * @brief Restituisce l'aula scelta (`ED3.1`).
     * @return Aula selezionata oppure `null` se la selezione è vuota.
     */
    public Aula getAula() {
        int indice = aula.getSelectionModel().getSelectedIndex();
        return indice < 0 ? null : elencoAule.get(indice);
    }

    /**
     * @brief Restituisce il docente responsabile (`ED3.2`).
     * @return Docente selezionato oppure `null` se la selezione è vuota.
     */
    public Docente getDocente() {
        int indice = docente.getSelectionModel().getSelectedIndex();
        return indice < 0 ? null : elencoDocenti.get(indice);
    }

    /**
     * @brief Restituisce il tipo di attività (`ED3.3`).
     * @return Tipo di attività selezionato.
     */
    public TipoAttivita getTipo() {
        return tipo.getValue();
    }

    /**
     * @brief Restituisce la denominazione dell'attività (`ED3.4`).
     * @return Denominazione inserita, senza spazi iniziali o finali.
     */
    public String getDenominazione() {
        return denominazione.getText().trim();
    }

    /**
     * @brief Restituisce il numero di partecipanti (`ED3.5`).
     * @return Numero intero inserito.
     * @throws NumberFormatException Se il testo non rappresenta un intero.
     */
    public int getPartecipanti() {
        return Integer.parseInt(partecipanti.getText().trim());
    }

    /**
     * @brief Restituisce la data della prenotazione o della prima occorrenza (`ED3.6`).
     * @return Data selezionata.
     */
    public LocalDate getData() {
        return data.getValue();
    }

    /**
     * @brief Restituisce l'ora di inizio (`ED3.6`).
     * @return Ora di inizio con precisione al minuto.
     * @throws DateTimeParseException Se il testo non è un orario valido in formato HH:mm.
     */
    public LocalTime getOraInizio() {
        return LocalTime.parse(oraInizio.getText().trim(), FORMATO_ORA);
    }

    /**
     * @brief Restituisce l'ora di fine (`ED3.6`).
     * @return Ora di fine con precisione al minuto.
     * @throws DateTimeParseException Se il testo non è un orario valido in formato HH:mm.
     */
    public LocalTime getOraFine() {
        return LocalTime.parse(oraFine.getText().trim(), FORMATO_ORA);
    }

    /**
     * @brief Indica se è attiva la ricorrenza settimanale (`FI13`, `IU15`).
     * @return `true` se l'Addetto sta inserendo una serie.
     */
    public boolean isRicorrente() {
        return ricorrente.isSelected();
    }

    /**
     * @brief Restituisce il termine della ricorrenza (`ED3.7`).
     * @return Data di termine selezionata, oppure `null` per una prenotazione singola.
     */
    public LocalDate getDataTermine() {
        return isRicorrente() ? dataTermine.getValue() : null;
    }

    /**
     * @brief Mostra le date in conflitto in ordine cronologico, preservando
     *        i dati del form (`FI13.2`, `IU16`).
     * @param[in] conflitti Conflitti rilevati sulle occorrenze.
     */
    public void mostraDateInConflitto(List<Conflitto> conflitti) {
        String date = conflitti.stream()
                .map(Conflitto::getData)
                .distinct()
                .sorted()
                .map(FORMATO_DATA::format)
                .collect(Collectors.joining(", "));

        dateInConflitto.setText(date.isEmpty() ? "" : "Date in conflitto: " + date);
    }

    /**
     * @brief Mostra un errore accanto al campo indicato (`IU21.1`, `IU21.2`).
     * @param[in] campo Chiave del campo interessato.
     * @param[in] messaggio Testo da visualizzare (`NF9.2`).
     */
    public void mostraErroreCampo(String campo, String messaggio) {
        // In modifica il termine non è visibile. Segnala il problema sulla data.
        if ("dataTermine".equals(campo) && !isRicorrente()) {
            campo = "data";
        }
        errori.getOrDefault(campo, erroreGenerale).setText(
                messaggio == null || messaggio.trim().isEmpty()
                        ? "Verificare i dati inseriti." : messaggio);
        aggiornaConferma();
    }
}