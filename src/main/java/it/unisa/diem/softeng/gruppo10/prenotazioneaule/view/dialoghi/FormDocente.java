/**
 * @file FormDocente.java
 * @brief Finestra di dialogo modale per inserimento e modifica di un docente (`IU8`, `IU9`).
 * @author Manuel Sabato
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.dialoghi;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Docente;
import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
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
 * @class FormDocente
 * @brief Gestisce l'acquisizione di e-mail istituzionale, nome e cognome
 *        con validazione prima della chiusura (`IU21.1`).
 */
public class FormDocente {

    @FXML private TextField email;
    @FXML private TextField nome;
    @FXML private TextField cognome;

    @FXML private Label erroreEmail;
    @FXML private Label erroreNome;
    @FXML private Label erroreCognome;
    @FXML private Label erroreGenerale;

    @FXML private Button conferma;
    @FXML private Button annulla;

    private final Stage finestra;
    private final List<Label> errori;
    private BooleanSupplier verifica;
    private boolean confermato;

    /**
     * @brief Costruisce il form in modalità inserimento di un nuovo docente (`IU8`).
     */
    public FormDocente() {
        URL risorsa = FormDocente.class.getResource("FormDocente.fxml");
        if (risorsa == null) {
            throw new IllegalStateException(
                    "FormDocente.fxml assente dal package dei dialoghi.");
        }

        FXMLLoader loader = new FXMLLoader(risorsa);
        loader.setController(this);

        Parent radice;
        try {
            radice = loader.load();
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Impossibile caricare FormDocente.fxml.", e);
        }

        finestra = new Stage();
        finestra.initModality(Modality.APPLICATION_MODAL);
        finestra.setTitle("Nuovo docente");
        finestra.setScene(new Scene(radice));

        errori = Arrays.asList(
                erroreEmail, erroreNome, erroreCognome, erroreGenerale);

        configuraCampi();
        configuraPulsanti();
    }

    /** @brief Riserva spazio ai soli messaggi visibili e associa ogni campo al suo errore. */
    private void configuraCampi() {
        for (Label errore : errori) {
            errore.visibleProperty().bind(errore.textProperty().isNotEmpty());
            errore.managedProperty().bind(errore.visibleProperty());
        }

        osservaCampo(email, erroreEmail);
        osservaCampo(nome, erroreNome);
        osservaCampo(cognome, erroreCognome);
    }

    /** @brief Controlla il campo modificato. Il gestore verifica dominio e unicità. */
    private void osservaCampo(TextField campo, Label errore) {
        errore.setText("Campo obbligatorio.");
        campo.textProperty().addListener((osservabile, prima, dopo) -> {
            String valore = dopo == null ? "" : dopo.trim();
            if (valore.isEmpty()) {
                errore.setText("Campo obbligatorio.");
            } else if (campo == email && !valore.matches("[^@\\s\\p{Z}]+@[^@\\s\\p{Z}]+")) {
                errore.setText("Inserire un indirizzo e-mail valido.");
            } else {
                errore.setText("");
            }
            erroreGenerale.setText("");
            if (finestra.isShowing()) {
                finestra.sizeToScene();
            }
        });
    }

    /** @brief Chiude il dialogo dopo l'annullamento o il salvataggio riuscito. */
    private void configuraPulsanti() {
        annulla.setOnAction(evento -> finestra.close());
        conferma.setDisable(true);
        conferma.setOnAction(evento -> {
            erroreGenerale.setText("");
            if (verifica.getAsBoolean()) {
                confermato = true;
                finestra.close();
            } else {
                // Adatta la finestra allo spazio richiesto dai messaggi.
                finestra.sizeToScene();
            }
        });
    }

    /**
     * @brief Costruisce il form precompilato per modificare un docente esistente (`IU9`).
     *
     * @param[in] docente Docente da modificare.
     * @pre `docente != null`
     */
    public FormDocente(Docente docente) {
        this();
        Objects.requireNonNull(docente, "Il docente da modificare è obbligatorio.");

        finestra.setTitle("Modifica docente");
        email.setText(docente.getEmail());
        nome.setText(docente.getNome());
        cognome.setText(docente.getCognome());
    }

    /**
     * @brief Visualizza il dialogo modale fino alla conferma valida o all'annullamento.
     *
     * @return `true` se confermato con successo, `false` se annullato.
     */
    public boolean mostra() {
        confermato = false;

        erroreGenerale.setText("");

        finestra.sizeToScene();
        finestra.showAndWait();
        return confermato;
    }

    /**
     * @brief Imposta il callback di verifica su `Archivio` alla pressione
     *        del tasto di conferma (`IU8`, `IU9`).
     *
     * @param[in] verifica `BooleanSupplier` che ritorna `true` per consentire
     *                     la chiusura del dialogo.
     */
    public void setOnConferma(BooleanSupplier verifica) {
        this.verifica = Objects.requireNonNull(
                verifica, "La verifica di conferma è obbligatoria.");
        conferma.disableProperty().bind(erroreEmail.visibleProperty()
                .or(erroreNome.visibleProperty()).or(erroreCognome.visibleProperty()));
    }

    /**
     * @brief Restituisce l'indirizzo e-mail istituzionale inserito (`ED2.1`).
     *
     * @return Stringa e-mail inserita nel campo.
     */
    public String getEmail() {
        return email.getText().trim();
    }

    /**
     * @brief Restituisce il nome del docente inserito (`ED2.3`).
     *
     * @return Nome inserito.
     */
    public String getNome() {
        return nome.getText().trim();
    }

    /**
     * @brief Restituisce il cognome del docente inserito (`ED2.2`).
     *
     * @return Cognome inserito.
     */
    public String getCognome() {
        return cognome.getText().trim();
    }

    /**
     * @brief Visualizza un messaggio di errore accanto al campo indicato
     *        senza chiudere il dialogo (`IU21.1`).
     *
     * @param[in] campo Nome del campo interessato.
     * @param[in] messaggio Testo dell'errore (`NF9.2`).
     */
    public void mostraErroreCampo(String campo, String messaggio) {
        Label destinazione = erroreGenerale;

        if ("email".equals(campo)) {
            destinazione = erroreEmail;
            email.requestFocus();
        } else if ("nome".equals(campo)) {
            destinazione = erroreNome;
            nome.requestFocus();
        } else if ("cognome".equals(campo)) {
            destinazione = erroreCognome;
            cognome.requestFocus();
        }

        destinazione.setText(messaggio == null || messaggio.trim().isEmpty()
                ? "Verificare i dati inseriti." : messaggio);
    }
}