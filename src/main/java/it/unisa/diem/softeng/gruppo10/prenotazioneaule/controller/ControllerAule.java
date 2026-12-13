/**
 * @file ControllerAule.java
 * @brief Controller dell'area Aule che coordina `VistaAule`, `FormAula` e `Archivio`.
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.controller;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Archivio;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Aula;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.ElementoNonTrovatoException;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.EliminazioneNonConsentitaException;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.PersistenzaException;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.dialoghi.FormAula;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre.VistaAule;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * @class ControllerAule
 * @brief Gestisce ricerca, inserimento, modifica ed eliminazione delle aule in risposta agli eventi della vista (`BF2`).
 */
public class ControllerAule {

    private Archivio archivio;
    private VistaAule vista;
    private boolean ricercaAttiva;
    private String criterioAttivo;
    private String testoAttivo;

    /**
     * @brief Costruisce il controller dell'area Aule collegando le callback della vista al modello.
     *
     * @param[in] archivio Facciata del modello applicativo.
     * @param[in] vista Vista grafica dedicata alle aule.
     * @pre `archivio != null && vista != null`
     */
    public ControllerAule(Archivio archivio, VistaAule vista) {
        this.archivio = Objects.requireNonNull(archivio, "L'archivio non può essere nullo.");
        this.vista = Objects.requireNonNull(vista, "La vista delle aule non può essere nulla.");
        this.ricercaAttiva = false;

        this.vista.setOnCerca(() -> onCerca());
        this.vista.setOnRimuoviCriterio(() -> onRimuoviCriterio());
        this.vista.setOnInserisci(() -> onInserisci());
        this.vista.setOnModifica(() -> onModifica());
        this.vista.setOnElimina(() -> onElimina());
    }

    /**
     * @brief Ricarica l'elenco delle aule applicando i criteri attivi e ripristinando la selezione (`IU2`, `IU6`).
     */
    public void aggiornaElenco() {
        Aula selezionata = vista.getAulaSelezionata();
        String codiceSelezionato = selezionata != null ? selezionata.getCodice() : null;

        List<Aula> elenco;
        if (!ricercaAttiva || testoAttivo == null || testoAttivo.isEmpty()) {
            elenco = archivio.getAule().getElenco();
        } else {
            String criterio = normalizzaCriterio(criterioAttivo);
            if ("codice".equals(criterio)) {
                elenco = archivio.getAule().filtraPerCodice(testoAttivo);
            } else if (criterio.startsWith("capienza")) {
                try {
                    int minima = Integer.parseInt(testoAttivo);
                    elenco = archivio.getAule().cercaPerCapienzaMinima(minima);
                } catch (NumberFormatException | DatiNonValidiException e) {
                    azzeraRicerca();
                    elenco = archivio.getAule().getElenco();
                }
            } else {
                elenco = archivio.getAule().cercaPerNome(testoAttivo);
            }
        }

        vista.mostraAule(elenco);
        vista.ripristinaSelezione(codiceSelezionato);
    }

    private void onCerca() {
        String criterio = vista.getCriterioRicerca();
        String testo = vista.getTestoRicerca() != null ? vista.getTestoRicerca().trim() : "";

        if (testo.isEmpty()) {
            azzeraRicerca();
            aggiornaElenco();
            return;
        }

        if (normalizzaCriterio(criterio).startsWith("capienza")) {
            int minima;
            try {
                minima = Integer.parseInt(testo);
            } catch (NumberFormatException e) {
                vista.mostraErrore("Inserire un numero intero positivo per la capienza minima.");
                return;
            }
            try {
                archivio.getAule().cercaPerCapienzaMinima(minima);
            } catch (DatiNonValidiException e) {
                vista.mostraErrore(messaggioSicuro(e, "La capienza minima deve essere almeno 1."));
                return;
            }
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
        FormAula form = new FormAula();
        form.setOnConferma(() -> {
            try {
                Aula nuova = new Aula(
                        form.getCodice(),
                        form.getNome(),
                        form.getEdificio(),
                        form.getPiano(),
                        form.getCapienza());
                archivio.inserisciAula(nuova);
                vista.mostraMessaggio("Aula inserita correttamente.");
                aggiornaElenco();
                vista.ripristinaSelezione(nuova.getCodice());
                return true;
            } catch (DatiNonValidiException e) {
                form.mostraErroreCampo(campoSicuro(e), messaggioSicuro(e, "Verificare i dati dell'aula."));
                return false;
            } catch (PersistenzaException e) {
                vista.mostraErrore(messaggioSicuro(
                        e, "Impossibile salvare l'aula. Lo stato precedente è stato ripristinato."));
                aggiornaElenco();
                return false;
            }
        });
        form.mostra();
    }

    private void onModifica() {
        Aula selezionata = vista.getAulaSelezionata();
        if (selezionata == null) {
            vista.mostraErrore("Selezionare un'aula da modificare.");
            return;
        }

        FormAula form = new FormAula(selezionata);
        form.setOnConferma(() -> {
            try {
                archivio.modificaAula(
                        selezionata.getCodice(),
                        form.getNome(),
                        form.getEdificio(),
                        form.getPiano(),
                        form.getCapienza());
                vista.mostraMessaggio("Aula modificata correttamente.");
                aggiornaElenco();
                vista.ripristinaSelezione(selezionata.getCodice());
                return true;
            } catch (DatiNonValidiException e) {
                form.mostraErroreCampo(campoSicuro(e), messaggioSicuro(e, "Verificare i dati dell'aula."));
                return false;
            } catch (ElementoNonTrovatoException e) {
                vista.mostraErrore("L'aula selezionata non è più presente in archivio.");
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
        Aula selezionata = vista.getAulaSelezionata();
        if (selezionata == null) {
            vista.mostraErrore("Selezionare un'aula da eliminare.");
            return;
        }

        int attive = archivio.getPrenotazioni().contaNonConcluse(selezionata);
        if (attive > 0) {
            vista.mostraErrore(messaggioEliminazioneBloccata(selezionata.getCodice(), attive));
            return;
        }

        boolean confermato = vista.chiediConferma(
                "Eliminare l'aula " + selezionata.getCodice() + " - " + selezionata.getNome() + "?");
        if (!confermato) {
            return;
        }

        try {
            archivio.eliminaAula(selezionata.getCodice());
            vista.mostraMessaggio("Aula eliminata correttamente.");
            aggiornaElenco();
        } catch (EliminazioneNonConsentitaException e) {
            vista.mostraErrore(messaggioEliminazioneBloccata(selezionata.getCodice(), e.getNumeroPrenotazioni()));
            aggiornaElenco();
        } catch (ElementoNonTrovatoException e) {
            vista.mostraErrore("L'aula selezionata non è più presente in archivio.");
            aggiornaElenco();
        } catch (PersistenzaException e) {
            vista.mostraErrore(messaggioSicuro(
                    e, "Impossibile eliminare l'aula. Lo stato precedente è stato ripristinato."));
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

    private String messaggioEliminazioneBloccata(String codice, int numeroPrenotazioni) {
        if (numeroPrenotazioni == 1) {
            return "Impossibile eliminare l'aula " + codice
                    + ": è presente 1 prenotazione in corso o futura.";
        }
        return "Impossibile eliminare l'aula " + codice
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
