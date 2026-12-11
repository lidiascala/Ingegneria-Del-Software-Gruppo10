/**
 * @file FormAula.java
 * @brief Finestra di dialogo modale per inserimento e modifica di un'aula (IU3, IU4).
 * @author Manuel Sabato
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.dialoghi;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Aula;

import java.io.IOException;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @class FormAula
 * @brief Raccoglie i dati dell'aula e mantiene aperta la finestra finché
 *        il controller non conferma il salvataggio (IU21.1).
 *
 * Il form deve essere creato e mostrato sul thread dell'applicazione JavaFX.
 */
public class FormAula {

    @FXML private TextField codice;
    @FXML private TextField nome;
    @FXML private TextField edificio;
    @FXML private TextField piano;
    @FXML private TextField capienza;

    @FXML private Label erroreCodice;
    @FXML private Label erroreNome;
    @FXML private Label erroreEdificio;
    @FXML private Label errorePiano;
    @FXML private Label erroreCapienza;
    @FXML private Label erroreGenerale;

    @FXML private Button conferma;
    @FXML private Button annulla;

    private final Stage finestra;
    private final Map<String, Label> errori = new LinkedHashMap<>();
    private final ObjectProperty<BooleanSupplier> verificaConferma =
            new SimpleObjectProperty<>();

    private boolean confermato;

    /**
     * @brief Costruisce il form in modalità inserimento di una nuova aula (IU3).
     */
    public FormAula() {
        URL risorsa = FormAula.class.getResource("FormAula.fxml");
        if (risorsa == null) {
            throw new IllegalStateException(
                    "Impossibile trovare FormAula.fxml nelle risorse del progetto.");
        }

        FXMLLoader loader = new FXMLLoader(risorsa);
        loader.setController(this);

        Parent contenuto;
        try {
            contenuto = loader.load();
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Impossibile caricare il modulo per la gestione delle aule.", e);
        }

        finestra = new Stage();
        finestra.initModality(Modality.APPLICATION_MODAL);
        finestra.setTitle("Nuova aula");
        finestra.setScene(new Scene(contenuto));

        Map<String, TextField> campi = new LinkedHashMap<>();
        campi.put("codice", codice);
        campi.put("nome", nome);
        campi.put("edificio", edificio);
        campi.put("piano", piano);
        campi.put("capienza", capienza);

        errori.put("codice", erroreCodice);
        errori.put("nome", erroreNome);
        errori.put("edificio", erroreEdificio);
        errori.put("piano", errorePiano);
        errori.put("capienza", erroreCapienza);

        // Una riga di errore occupa spazio soltanto quando è visibile.
        for (Label etichetta : errori.values()) {
            etichetta.managedProperty().bind(etichetta.visibleProperty());
        }
        erroreGenerale.managedProperty().bind(erroreGenerale.visibleProperty());

        // La conferma richiede sia dati validi sia il collegamento al controller.
        conferma.disableProperty().bind(
                verificaConferma.isNull()
                        .or(erroreCodice.visibleProperty())
                        .or(erroreNome.visibleProperty())
                        .or(erroreEdificio.visibleProperty())
                        .or(errorePiano.visibleProperty())
                        .or(erroreCapienza.visibleProperty()));

        Consumer<String> validaCampo = campo -> {
            String valore = campi.get(campo).getText().trim();
            String messaggio = "";

            if (valore.isEmpty()) {
                messaggio = "Campo obbligatorio.";
            } else if ("codice".equals(campo)) {
                if (!valore.codePoints().allMatch(Character::isLetterOrDigit)) {
                    messaggio = "Il codice può contenere solo lettere e cifre.";
                }
            } else if ("piano".equals(campo) || "capienza".equals(campo)) {
                try {
                    int numero = Integer.parseInt(valore);
                    if ("capienza".equals(campo) && numero < 1) {
                        messaggio = "La capienza deve essere di almeno un posto.";
                    }
                } catch (NumberFormatException e) {
                    messaggio = "Inserire un numero intero valido.";
                }
            }

            Label etichetta = errori.get(campo);
            etichetta.setText(messaggio);
            etichetta.setVisible(!messaggio.isEmpty());
        };

        // Correggere un campo aggiorna il suo errore e conserva quelli degli altri.
        for (Map.Entry<String, TextField> voce : campi.entrySet()) {
            String campo = voce.getKey();
            voce.getValue().textProperty().addListener(
                    (osservabile, precedente, nuovo) -> {
                        validaCampo.accept(campo);
                        erroreGenerale.setVisible(false);
                    });
            validaCampo.accept(campo);
        }

        conferma.setOnAction(evento -> {
            erroreGenerale.setVisible(false);

            if (verificaConferma.get().getAsBoolean()) {
                confermato = true;
                finestra.close();
            }
        });

        annulla.setOnAction(evento -> finestra.close());
    }

    /**
     * @brief Costruisce il form in modalità modifica precompilando i campi
     *        con i dati dell'aula esistente (IU4).
     *
     * Il codice identificativo è visibile e in sola lettura (ED1.1).
     *
     * @param[in] aula Aula da modificare.
     * @pre aula != null
     */
    public FormAula(Aula aula) {
        this();
        Objects.requireNonNull(aula, "Indicare l'aula da modificare.");

        finestra.setTitle("Modifica aula");

        codice.setText(aula.getCodice());
        codice.setEditable(false);

        nome.setText(aula.getNome());
        edificio.setText(aula.getEdificio());
        piano.setText(Integer.toString(aula.getPiano()));
        capienza.setText(Integer.toString(aula.getCapienza()));
    }

    /**
     * @brief Mostra il dialogo modale e attende la scelta dell'Addetto.
     *
     * @return true se il controller ha confermato il salvataggio,
     *         false se l'Addetto ha annullato o chiuso la finestra.
     */
    public boolean mostra() {
        confermato = false;
        finestra.sizeToScene();
        finestra.showAndWait();
        return confermato;
    }

    /**
     * @brief Imposta il controllo eseguito dal controller alla conferma (IU3, IU4).
     *
     * Se il controllo restituisce false, il dialogo resta aperto con i dati inseriti.
     *
     * @param[in] verifica Funzione che restituisce true se il salvataggio riesce.
     */
    public void setOnConferma(BooleanSupplier verifica) {
        verificaConferma.set(Objects.requireNonNull(
                verifica, "Indicare la verifica da eseguire alla conferma."));
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula (ED1.1).
     * @return Il codice inserito nel form.
     */
    public String getCodice() {
        return codice.getText().trim();
    }

    /**
     * @brief Restituisce il nome dell'aula (ED1.2).
     * @return Il nome inserito nel form.
     */
    public String getNome() {
        return nome.getText().trim();
    }

    /**
     * @brief Restituisce l'edificio dell'aula (ED1.3).
     * @return La denominazione dell'edificio.
     */
    public String getEdificio() {
        return edificio.getText().trim();
    }

    /**
     * @brief Restituisce il piano dell'aula (ED1.4).
     * @pre Il campo piano contiene un intero valido.
     * @return Il piano, anche negativo per i piani interrati.
     */
    public int getPiano() {
        return Integer.parseInt(piano.getText().trim());
    }

    /**
     * @brief Restituisce la capienza dell'aula (ED1.5).
     * @pre Il campo capienza contiene un intero positivo.
     * @return Il numero di posti disponibili.
     */
    public int getCapienza() {
        return Integer.parseInt(capienza.getText().trim());
    }

    /**
     * @brief Mostra l'errore sotto il campo interessato e conserva i dati inseriti
     *        (IU21.1, NF9.2).
     *
     * Per un campo vuoto o sconosciuto il messaggio viene mostrato
     * nell'area generale del form.
     *
     * @param[in] campo Nome del campo indicato dal controller.
     * @param[in] messaggio Motivo dell'errore da mostrare all'Addetto.
     */
    public void mostraErroreCampo(String campo, String messaggio) {
        Label etichetta = errori.getOrDefault(campo, erroreGenerale);
        String testo = messaggio == null || messaggio.trim().isEmpty()
                ? "Verificare i dati inseriti."
                : messaggio;

        etichetta.setText(testo);
        etichetta.setVisible(true);
        finestra.sizeToScene();
    }
}