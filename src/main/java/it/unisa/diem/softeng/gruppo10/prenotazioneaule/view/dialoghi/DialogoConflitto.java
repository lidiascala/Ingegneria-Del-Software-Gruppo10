/**
*@file DialogoConflitto.java
*@brief Dialogo per la segnalazione di un conflitto e l'eventuale scelta di un'alternativa (FI19, IU16.1).
*@author Manuel Sabato
*@author Lidia Scala 
*/
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.dialoghi;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Conflitto;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Prenotazione;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;

/**
 * @class DialogoConflitto
 * @brief Mostra causa e prenotazioni sovrapposte per una data in conflitto (`FI25`) e permette
 *        all'Addetto di accettare una delle alternative calcolate oppure annullare (`FI19.3`).
 *
 * Il layout del contenuto è definito in `DialogoConflitto.fxml` (modificabile con Scene Builder);
 * i pulsanti sono gestiti dal `DialogPane` del dialogo.
 */
public class DialogoConflitto {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");

    private final Dialog<Prenotazione> dialogo;

    @FXML
    private ListView<Prenotazione> elencoAlternative;
    @FXML
    private Label lblCausa;
    @FXML
    private ListView<Prenotazione> elencoConflitti;
    @FXML
    private Label lblAlternative;
    @FXML
    private Label lblNessunaAlternativa;

    /**
     * @brief Costruisce il dialogo di risoluzione conflitto per una specifica data.
     *
     * @param[in] conflittoData Dettaglio del conflitto rilevato su aula e/o docente.
     * @param[in] alternative Elenco delle alternative valide proposte (`0..2` elementi).
     * @pre `conflittoData != null && alternative != null`
     */
    public DialogoConflitto(Conflitto conflittoData, List<Prenotazione> alternative) {
        dialogo = new Dialog<>();
        dialogo.setTitle("Conflitto di prenotazione");
        dialogo.setHeaderText("Conflitto rilevato il " + conflittoData.getData().format(FORMATO_DATA));
        dialogo.getDialogPane().setContent(caricaContenuto());

        lblCausa.setText(descriviCausa(conflittoData));

        elencoConflitti.setItems(FXCollections.observableArrayList(conflittoData.getPrenotazioniInConflitto()));
        elencoConflitti.setCellFactory(lista -> creaCella(true));

        elencoAlternative.setItems(FXCollections.observableArrayList(alternative));
        elencoAlternative.setCellFactory(lista -> creaCella(false));

        ButtonType annulla = new ButtonType(alternative.isEmpty() ? "Chiudi" : "Annulla",
                ButtonData.CANCEL_CLOSE);

        if (alternative.isEmpty()) {
            nascondi(lblAlternative);
            nascondi(elencoAlternative);
            dialogo.getDialogPane().getButtonTypes().add(annulla);
        } else {
            nascondi(lblNessunaAlternativa);

            ButtonType accetta = new ButtonType("Accetta alternativa", ButtonData.OK_DONE);
            dialogo.getDialogPane().getButtonTypes().addAll(accetta, annulla);

            Node pulsanteAccetta = dialogo.getDialogPane().lookupButton(accetta);
            pulsanteAccetta.disableProperty().bind(
                    elencoAlternative.getSelectionModel().selectedItemProperty().isNull());

            

            dialogo.setResultConverter(pulsante
                    -> pulsante == accetta ? elencoAlternative.getSelectionModel().getSelectedItem() : null);
        }
    }

    /**
     * @brief Mostra il dialogo e attende la scelta dell'Addetto.
     *
     * @return L'alternativa accettata, oppure `null` se l'Addetto annulla o chiude il dialogo.
     */
    public Prenotazione mostra() {
        return dialogo.showAndWait().orElse(null);
    }

    /**
     * @brief Carica il contenuto grafico da `DialogoConflitto.fxml`, usando questo oggetto come controller.
     *
     * @return Il nodo radice del contenuto.
     */
    private Parent caricaContenuto() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("DialogoConflitto.fxml"));
        loader.setController(this);
        try {
            return loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Impossibile caricare DialogoConflitto.fxml", e);
        }
    }

    /**
     * @brief Nasconde un nodo senza lasciare spazio vuoto nel layout.
     *
     * @param[in] nodo Nodo da nascondere.
     */
    private static void nascondi(Node nodo) {
        nodo.setVisible(false);
        nodo.setManaged(false);
    }

    /**
     * @brief Traduce la causa del conflitto in una frase leggibile dall'Addetto.
     *
     * @param[in] conflitto Conflitto di cui descrivere la causa.
     * @return Descrizione testuale della causa.
     */
    private String descriviCausa(Conflitto conflitto) {
        switch (conflitto.getCausa()) {
            case AULA_OCCUPATA:
                return "L'aula richiesta è già occupata nella fascia oraria indicata.";
            case DOCENTE_IMPEGNATO:
                return "Il docente è già impegnato in un'altra prenotazione nella fascia oraria indicata.";
            default:
                return "L'aula è già occupata e il docente è già impegnato nella fascia oraria indicata.";
        }
    }

    /**
     * @brief Crea una cella che mostra una prenotazione in forma leggibile.
     *
     * @param[in] conDettagli Se `true` mostra anche docente e attività.
     * @return La cella da usare nella `ListView`.
     */
    private ListCell<Prenotazione> creaCella(boolean conDettagli) {
        return new ListCell<Prenotazione>() {
            @Override
            protected void updateItem(Prenotazione p, boolean vuota) {
                super.updateItem(p, vuota);
                if (vuota || p == null) {
                    setText(null);
                    return;
                }
                String testo = "Aula " + p.getAula().getCodice() + " (" + p.getAula().getNome() + ") - "
                        + p.getData().format(FORMATO_DATA) + ", "
                        + p.getOraInizio().format(FORMATO_ORA) + "-" + p.getOraFine().format(FORMATO_ORA);
                if (conDettagli) {
                    testo += " - " + p.getDocente().getCognome() + " " + p.getDocente().getNome()
                            + " - " + p.getDenominazione();
                }
                setText(testo);
            }
        };
    }
}