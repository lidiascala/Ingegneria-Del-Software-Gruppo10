/**
 * @file ControllerDocenti.java
 * @brief Controller dell'area Docenti che coordina `VistaDocenti`, `FormDocente` e `Archivio`.
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.controller;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Archivio;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Docente;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.ElementoNonTrovatoException;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.EliminazioneNonConsentitaException;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.PersistenzaException;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.dialoghi.FormDocente;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre.VistaDocenti;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * @class ControllerDocenti
 * @brief Gestisce consultazione, ricerca, inserimento, modifica ed eliminazione dei docenti (`BF3`).
 */
public class ControllerDocenti {

    private Archivio archivio;
    private VistaDocenti vista;
    private boolean ricercaAttiva;
    private String criterioAttivo;
    private String testoAttivo;

    /**
     * @brief Costruisce il controller dell'area Docenti collegando vista e modello.
     *
     * @param[in] archivio Facciata del modello applicativo.
     * @param[in] vista Vista grafica dedicata ai docenti.
     * @pre `archivio != null && vista != null`
     */
    public ControllerDocenti(Archivio archivio, VistaDocenti vista) {
        this.archivio = Objects.requireNonNull(archivio, "L'archivio non può essere nullo.");
        this.vista = Objects.requireNonNull(vista, "La vista dei docenti non può essere nulla.");
        this.ricercaAttiva = false;

        this.vista.setOnCerca(() -> onCerca());
        this.vista.setOnRimuoviCriterio(() -> onRimuoviCriterio());
        this.vista.setOnInserisci(() -> onInserisci());
        this.vista.setOnModifica(() -> onModifica());
        this.vista.setOnElimina(() -> onElimina());
    }

    /**
    * @brief Ricarica l'elenco dei docenti applicando
    *        i criteri di ricerca attivi e ripristinando
    *        la selezione (`IU2`, `IU11`, `IU12`).
    */
    public void aggiornaElenco() {

        Docente selezionato = vista.getDocenteSelezionato();

        UUID idSelezionato = selezionato != null
               ? selezionato.getId()
               : null;

        List<Docente> elenco;

        if (!ricercaAttiva || testoAttivo == null || testoAttivo.isEmpty()) {

           elenco = archivio.getDocenti().getElenco();

        } else {

            String criterio = normalizzaCriterio(criterioAttivo);

            if ("nome".equals(criterio)) {

                elenco = archivio.getDocenti().cercaPerNome(testoAttivo);

            } else if (criterio.contains("mail")) {

               elenco = archivio.getDocenti().cercaPerEmail(testoAttivo);

            } else {

               elenco = archivio.getDocenti().cercaPerCognome(testoAttivo);
           }
       }

       vista.mostraDocenti(elenco);
       vista.ripristinaSelezione(idSelezionato);
   }

    private void onCerca() {
        String criterio = vista.getCriterioRicerca();
        String testo = vista.getTestoRicerca() != null ? vista.getTestoRicerca().trim() : "";

        if (testo.isEmpty()) {
            azzeraRicerca();
            aggiornaElenco();
            return;
        }

        this.ricercaAttiva = true;
        this.criterioAttivo = criterio;
        this.testoAttivo = testo;
        aggiornaElenco();
    }

    private void onRimuoviCriterio() {
        azzeraRicerca();
        aggiornaElenco();
    }

    private void onInserisci() {
        FormDocente form = new FormDocente();
        form.setOnConferma(() -> {
            try {
                Docente nuovo = new Docente(form.getEmail(), form.getNome(), form.getCognome());
                archivio.inserisciDocente(nuovo);
                vista.mostraMessaggio("Docente registrato correttamente.");
                aggiornaElenco();
                vista.ripristinaSelezione(nuovo.getId());
                return true;
            } catch (DatiNonValidiException e) {
                form.mostraErroreCampo(campoSicuro(e), messaggioSicuro(e, "Verificare i dati del docente."));
                return false;
            } catch (PersistenzaException e) {
                vista.mostraErrore(messaggioSicuro(
                        e, "Impossibile salvare il docente. Lo stato precedente è stato ripristinato."));
                aggiornaElenco();
                return false;
            }
        });
        form.mostra();
    }

    private void onModifica() {
        Docente selezionato = vista.getDocenteSelezionato();
        if (selezionato == null) {
            vista.mostraErrore("Selezionare un docente da modificare.");
            return;
        }

        String emailAttuale = selezionato.getEmail();
        UUID idDocente = selezionato.getId();

        FormDocente form = new FormDocente(selezionato);
        form.setOnConferma(() -> {
            try {
                archivio.modificaDocente(emailAttuale, form.getNome(), form.getCognome(), form.getEmail());
                vista.mostraMessaggio("Docente modificato correttamente.");
                aggiornaElenco();
                vista.ripristinaSelezione(idDocente);
                return true;
            } catch (DatiNonValidiException e) {
                form.mostraErroreCampo(campoSicuro(e), messaggioSicuro(e, "Verificare i dati del docente."));
                return false;
            } catch (ElementoNonTrovatoException e) {
                vista.mostraErrore("Il docente selezionato non è più presente in archivio.");
                aggiornaElenco();
                return false;
            } catch (PersistenzaException e) {
                vista.mostraErrore(messaggioSicuro(
                        e, "Impossibile salvare la modifica. Lo stato precedente è stato ripristinato."));
                aggiornaElenco();
                return false;
            }
        });
        form.mostra();
    }

    private void onElimina() {
        Docente selezionato = vista.getDocenteSelezionato();
        if (selezionato == null) {
            vista.mostraErrore("Selezionare un docente da eliminare.");
            return;
        }

        int attive = archivio.getPrenotazioni().contaNonConcluse(selezionato);
        if (attive > 0) {
            vista.mostraErrore(messaggioEliminazioneBloccata(selezionato, attive));
            return;
        }

        boolean confermato = vista.chiediConferma("Eliminare il docente "
                + selezionato.getCognome() + " " + selezionato.getNome()
                + " (" + selezionato.getEmail() + ")?");
        if (!confermato) {
            return;
        }

        try {
            archivio.eliminaDocente(selezionato.getEmail());
            vista.mostraMessaggio("Docente eliminato correttamente.");
            aggiornaElenco();
        } catch (EliminazioneNonConsentitaException e) {
            vista.mostraErrore(messaggioEliminazioneBloccata(selezionato, e.getNumeroPrenotazioni()));
            aggiornaElenco();
        } catch (ElementoNonTrovatoException e) {
            vista.mostraErrore("Il docente selezionato non è più presente in archivio.");
            aggiornaElenco();
        } catch (PersistenzaException e) {
            vista.mostraErrore(messaggioSicuro(
                    e, "Impossibile eliminare il docente. Lo stato precedente è stato ripristinato."));
            aggiornaElenco();
        }
    }

    private void azzeraRicerca() {
        this.ricercaAttiva = false;
        this.criterioAttivo = null;
        this.testoAttivo = null;
    }

    private String normalizzaCriterio(String criterio) {
        return criterio == null ? "" : criterio.trim().toLowerCase(Locale.ROOT);
    }

    private String messaggioEliminazioneBloccata(Docente docente, int numeroPrenotazioni) {
        String nominativo = docente.getCognome() + " " + docente.getNome();
        if (numeroPrenotazioni == 1) {
            return "Impossibile eliminare il docente " + nominativo
                    + ": è presente 1 prenotazione in corso o futura.";
        }
        return "Impossibile eliminare il docente " + nominativo
                + ": sono presenti " + numeroPrenotazioni + " prenotazioni in corso o future.";
    }

    private String campoSicuro(DatiNonValidiException e) {
        return e.getCampo() != null ? e.getCampo() : "";
    }

    private String messaggioSicuro(Exception e, String predefinito) {
        String messaggio = e.getMessage();
        return (messaggio != null && !messaggio.trim().isEmpty()) ? messaggio : predefinito;
    }
}
