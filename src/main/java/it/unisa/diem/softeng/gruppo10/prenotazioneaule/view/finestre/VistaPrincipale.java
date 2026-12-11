/**
 * @file VistaPrincipale.java
 * @brief Finestra principale dell'applicazione che ospita la navigazione tra le tre aree (`IU1`).
 * @author Andrea Sabatino Ripa
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * @class VistaPrincipale
 * @brief Contenitore principale della GUI (`VistaAule`, `VistaDocenti`, `VistaPrenotazioni`) e gestore dei messaggi globali di avvio (`BF1`).
 */
public class VistaPrincipale {

    private static final String FXML_FILE = "VistaPrincipale.fxml";
    private static final double LARGHEZZA_MINIMA = 1024;
    private static final double ALTEZZA_MINIMA = 768;

    private VistaAule vistaAule;
    private VistaDocenti vistaDocenti;
    private VistaPrenotazioni vistaPrenotazioni;

    private final Stage stage;
    private final TabPane tabPane;
    private Consumer<Area> onCambioArea;

    @FXML private Tab tabAule;
    @FXML private Tab tabDocenti;
    @FXML private Tab tabPrenotazioni;

    /**
     * @brief Costruisce la finestra principale e le tre viste delle aree funzionali caricando `VistaPrincipale.fxml`.
     */
    public VistaPrincipale() {
        this.tabPane = caricaFxml();
        this.vistaAule = new VistaAule();
        this.vistaDocenti = new VistaDocenti();
        this.vistaPrenotazioni = new VistaPrenotazioni();

        tabAule.setContent(vistaAule.getRadice());
        tabAule.setUserData(Area.AULE);

        tabDocenti.setContent(vistaDocenti.getRadice());
        tabDocenti.setUserData(Area.DOCENTI);

        tabPrenotazioni.setContent(vistaPrenotazioni.getRadice());
        tabPrenotazioni.setUserData(Area.PRENOTAZIONI);

        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, vecchio, nuovo) -> {
            if (nuovo != null && onCambioArea != null) {
                Area areaAttiva = (Area) nuovo.getUserData();
                if (areaAttiva != null) {
                    onCambioArea.accept(areaAttiva);
                }
            }
        });

        this.stage = new Stage();
        this.stage.setTitle("Prenotazione Aule");
        this.stage.setResizable(true);
        this.stage.setMinWidth(LARGHEZZA_MINIMA);
        this.stage.setMinHeight(ALTEZZA_MINIMA);
        this.stage.setScene(new Scene(this.tabPane, 1100, ALTEZZA_MINIMA));
    }

    private TabPane caricaFxml() {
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

    // --- Helper package-private condivisi dalle viste di view.finestre (evitano duplicazione) ---

    static void esegui(Runnable azione) {
        if (azione != null) {
            azione.run();
        }
    }

    static Alert creaAlert(Parent nodo, Alert.AlertType tipo, String titolo, String messaggio) {
        Window owner = (nodo != null && nodo.getScene() != null) ? nodo.getScene().getWindow() : null;
        return creaAlertConOwner(owner, tipo, titolo, messaggio);
    }

    private static Alert creaAlertConOwner(Window owner, Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        if (owner != null && owner.isShowing()) {
            alert.initOwner(owner);
        }
        return alert;
    }

    static void configuraTastieraConferma(Alert alert, ButtonType pulsanteAnnulla, ButtonType... altri) {
        Button nodoAnnulla = (Button) alert.getDialogPane().lookupButton(pulsanteAnnulla);
        nodoAnnulla.setDefaultButton(false);
        nodoAnnulla.setCancelButton(true);
        impostaInvioSuFocus(nodoAnnulla);

        for (ButtonType bt : altri) {
            Button nodo = (Button) alert.getDialogPane().lookupButton(bt);
            nodo.setDefaultButton(false);
            impostaInvioSuFocus(nodo);
        }
        alert.setOnShown(e -> nodoAnnulla.requestFocus());
    }

    private static void impostaInvioSuFocus(Button pulsante) {
        pulsante.addEventHandler(KeyEvent.KEY_PRESSED, evento -> {
            if (evento.getCode() == KeyCode.ENTER) {
                pulsante.fire();
                evento.consume();
            }
        });
    }

    static void mostraInformazione(Parent nodo, String messaggio) {
        Alert alert = creaAlert(nodo, Alert.AlertType.INFORMATION, "Informazione", messaggio);
        alert.getButtonTypes().setAll(new ButtonType("OK", ButtonBar.ButtonData.OK_DONE));
        alert.showAndWait();
    }

    static void mostraErroreDialogo(Parent nodo, String messaggio) {
        Alert alert = creaAlert(nodo, Alert.AlertType.ERROR, "Errore", messaggio);
        alert.getButtonTypes().setAll(new ButtonType("OK", ButtonBar.ButtonData.OK_DONE));
        alert.showAndWait();
    }

    static boolean chiediConfermaEliminazione(Parent nodo, String titolo, String messaggio) {
        Alert alert = creaAlert(nodo, Alert.AlertType.CONFIRMATION, titolo, messaggio);
        ButtonType tipoAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType tipoElimina = new ButtonType("Elimina", ButtonBar.ButtonData.OK_DONE);
        alert.getButtonTypes().setAll(tipoAnnulla, tipoElimina);
        configuraTastieraConferma(alert, tipoAnnulla, tipoElimina);
        Optional<ButtonType> scelta = alert.showAndWait();
        return scelta.isPresent() && scelta.get() == tipoElimina;
    }

    // --- Metodi pubblici (interfaccia invariata dal Design) ---

    /**
     * @brief Restituisce la sotto-vista dell'area Aule.
     *
     * @return Istanza di `VistaAule`.
     */
    public VistaAule getVistaAule() {
        return vistaAule;
    }

    /**
     * @brief Restituisce la sotto-vista dell'area Docenti.
     *
     * @return Istanza di `VistaDocenti`.
     */
    public VistaDocenti getVistaDocenti() {
        return vistaDocenti;
    }

    /**
     * @brief Restituisce la sotto-vista dell'area Prenotazioni.
     *
     * @return Istanza di `VistaPrenotazioni`.
     */
    public VistaPrenotazioni getVistaPrenotazioni() {
        return vistaPrenotazioni;
    }

    /**
     * @brief Visualizza la finestra principale all'avvio dell'applicazione.
     */
    public void mostra() {
        stage.show();
        stage.toFront();
    }

    /**
     * @brief Mostra un avviso non bloccante (es. fallback su configurazione non valida all'avvio, `FI27`).
     *
     * @param[in] messaggio Testo dell'avviso da presentare all'Addetto.
     */
    public void mostraAvviso(String messaggio) {
        Alert alert = creaAlertConOwner(stage, Alert.AlertType.WARNING, "Avviso di configurazione", messaggio);
        alert.getButtonTypes().setAll(new ButtonType("OK", ButtonBar.ButtonData.OK_DONE));
        alert.showAndWait();
    }

    /**
     * @brief Chiede all'Addetto se proseguire con un archivio vuoto quando il file locale risulta danneggiato (`FI26.2`).
     *
     * @param[in] messaggio Messaggio che descrive il problema sul file di archivio.
     * @return `true` se l'Addetto sceglie di proseguire con archivio vuoto, `false` se preferisce chiudere.
     */
    public boolean chiediSeProseguireConArchivioVuoto(String messaggio) {
        Alert alert = creaAlertConOwner(stage, Alert.AlertType.CONFIRMATION, "Archivio danneggiato", messaggio);
        ButtonType tipoChiudi = new ButtonType("Chiudi applicazione", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType tipoProsegui = new ButtonType("Prosegui con archivio vuoto", ButtonBar.ButtonData.OK_DONE);
        alert.getButtonTypes().setAll(tipoChiudi, tipoProsegui);
        configuraTastieraConferma(alert, tipoChiudi, tipoProsegui);
        Optional<ButtonType> scelta = alert.showAndWait();
        return scelta.isPresent() && scelta.get() == tipoProsegui;
    }

    /**
     * @brief Chiude la finestra principale e termina la sessione grafica.
     */
    public void chiudi() {
        stage.close();
    }

    /**
     * @brief Registra l'azione da invocare al cambio di area selezionata dall'Addetto (`IU1`, `IU2`).
     *
     * @param[in] azione Callback `Consumer<Area>` che riceve la nuova area attiva.
     */
    public void setOnCambioArea(Consumer<Area> azione) {
        this.onCambioArea = azione;
    }
}
