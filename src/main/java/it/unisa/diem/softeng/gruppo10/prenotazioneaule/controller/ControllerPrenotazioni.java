/**
 * @file ControllerPrenotazioni.java
 * @brief Controller dell'area Prenotazioni che coordina ricerca disponibilita, serie, conflitti e alternative.
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.controller;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Archivio;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Aula;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Conflitto;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Docente;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.ElementoNonTrovatoException;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.PersistenzaException;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Prenotazione;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.SovrapposizioneException;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.dialoghi.DialogoConflitto;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.dialoghi.FormPrenotazione;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre.SceltaCancellazione;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre.VistaPrenotazioni;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @class ControllerPrenotazioni
 * @brief Gestisce i flussi di prenotazione singola (`BF5`), ricorrente (`BF6`), modifica (`BF8`),
 *        cancellazione (`BF7`), disponibilita (`BF4`) e risoluzione conflitti (`BF9`).
 */
public class ControllerPrenotazioni {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Archivio archivio;
    private VistaPrenotazioni vista;
    private Aula filtroAulaAttivo;
    private Docente filtroDocenteAttivo;
    private FormPrenotazione formCorrente;

    /**
     * @brief Costruisce il controller dell'area Prenotazioni registrando tutti gli handler sulla vista.
     *
     * @param[in] archivio Facciata del modello applicativo.
     * @param[in] vista Vista grafica dedicata alle prenotazioni.
     * @pre `archivio != null && vista != null`
     */
    public ControllerPrenotazioni(Archivio archivio, VistaPrenotazioni vista) {
        this.archivio = archivio;
        this.vista = vista;

        this.vista.setOnFiltra(() -> onFiltra());
        this.vista.setOnRimuoviFiltri(() -> onRimuoviFiltri());
        this.vista.setOnCercaDisponibili(() -> onCercaDisponibili());
        this.vista.setOnPrenotaDaDisponibilita(() -> onPrenotaDaDisponibilita());
        this.vista.setOnInserisci(() -> onInserisci());
        this.vista.setOnModifica(() -> onModifica());
        this.vista.setOnCancella(() -> onCancella());
    }

    /**
     * @brief Aggiorna tabella prenotazioni, opzioni dei filtri e selezione attiva al ritorno nell'area (`IU2`, `IU17`).
     */
    public void aggiornaElenco() {
        Prenotazione selezionata = vista.getPrenotazioneSelezionata();
        UUID idSelezionata = selezionata != null ? selezionata.getId() : null;

        List<Aula> aule = archivio.getAule().getElenco();
        List<Docente> docenti = archivio.getDocenti().getElenco();

        this.filtroAulaAttivo = trovaAulaCorrispondente(aule, filtroAulaAttivo);
        this.filtroDocenteAttivo = trovaDocenteCorrispondente(docenti, filtroDocenteAttivo);

        vista.setElenchiFiltri(aule, docenti);
        vista.ripristinaFiltri(filtroAulaAttivo, filtroDocenteAttivo);

        List<Prenotazione> filtrate = archivio.getPrenotazioni().filtra(filtroAulaAttivo, filtroDocenteAttivo);
        vista.mostraPrenotazioni(filtrate);
        vista.ripristinaSelezione(idSelezionata);
    }

    private void onFiltra() {
        this.filtroAulaAttivo = vista.getFiltroAula();
        this.filtroDocenteAttivo = vista.getFiltroDocente();
        aggiornaElenco();
    }

    private void onRimuoviFiltri() {
        this.filtroAulaAttivo = null;
        this.filtroDocenteAttivo = null;
        aggiornaElenco();
    }

    private void onCercaDisponibili() {
        LocalDate data = vista.getDataRicerca();
        LocalTime inizio = vista.getInizioRicerca();
        LocalTime fine = vista.getFineRicerca();
        Integer capienzaMinima = vista.getCapienzaMinimaRicerca();

        try {
            List<Aula> disponibili = archivio.getPrenotazioni().auleDisponibili(
                    archivio.getAule().getElenco(), data, inizio, fine, capienzaMinima);
            vista.mostraAuleDisponibili(disponibili);
        } catch (DatiNonValidiException e) {
            vista.mostraErroreCampo(e.getCampo(), e.getMessage());
        }
    }

    /**
    * @brief Avvia l'inserimento di una prenotazione a partire
    *        dall'aula selezionata nei risultati della ricerca (IU13.1).
    *
    * Verifica la presenza e la correttezza dei dati temporali
    * prima della precompilazione del form di prenotazione.
    */
    private void onPrenotaDaDisponibilita() {
        Aula aula = vista.getAulaDisponibileSelezionata();

        if (aula == null) {
            vista.mostraErrore("Selezionare un'aula disponibile dall'elenco.");
           return;
       }

       LocalDate data = vista.getDataRicerca();
       LocalTime inizio = vista.getInizioRicerca();
       LocalTime fine = vista.getFineRicerca();

       if (data == null) {
           vista.mostraErroreCampo("data", "Inserire una data valida.");
           return;
       }

       if (inizio == null) {
           vista.mostraErroreCampo("oraInizio", "Inserire un'ora di inizio valida.");
           return;
       }

       if (fine == null) {
           vista.mostraErroreCampo("oraFine", "Inserire un'ora di fine valida.");
           return;
       }

       if (!fine.isAfter(inizio)) {
           vista.mostraErroreCampo("oraFine", "L'ora di fine deve essere successiva all'ora di inizio.");
           return;
       }

       apriFormInserimento(aula, data, inizio, fine);
   }

    private void onInserisci() {
        apriFormInserimento(null, null, null, null);
    }

    private void onModifica() {
        Prenotazione originale = vista.getPrenotazioneSelezionata();
        if (originale == null) {
            vista.mostraErrore("Selezionare una prenotazione da modificare.");
            return;
        }

        if (originale.isIniziata(archivio.getPrenotazioni().adesso())) {
            vista.mostraErrore("Impossibile modificare una prenotazione già iniziata.");
            return;
        }

        List<Aula> aule = archivio.getAule().getElenco();
        List<Docente> docenti = archivio.getDocenti().getElenco();
        FormPrenotazione form = new FormPrenotazione(aule, docenti, originale);
        form.setOnConferma(() -> salvaConAlternative(form, originale));
        form.mostra();
    }

    private void onCancella() {
        Prenotazione selezionata = vista.getPrenotazioneSelezionata();
        if (selezionata == null) {
            vista.mostraErrore("Selezionare una prenotazione da cancellare.");
            return;
        }

        String descrizione = formattaDescrizione(selezionata);
        boolean occorrenzaFutura = selezionata.isOccorrenza()
                && !selezionata.isIniziata(archivio.getPrenotazioni().adesso());

        try {
            if (occorrenzaFutura) {
                int totale = archivio.getPrenotazioni().contaOccorrenzeDaRimuovere(selezionata);
                SceltaCancellazione scelta = vista.chiediTipoCancellazioneSerie(
                        "Come vuoi procedere con la cancellazione dell'occorrenza \"" + descrizione + "\"?",
                        totale);
                if (scelta == SceltaCancellazione.OCCORRENZA_E_SUCCESSIVE) {
                    int rimosse = archivio.cancellaOccorrenzaESuccessive(selezionata);
                    aggiornaElenco();
                    vista.mostraMessaggio("Cancellate " + rimosse + " prenotazioni.");
                } else if (scelta == SceltaCancellazione.SOLO_OCCORRENZA) {
                    archivio.cancellaPrenotazione(selezionata);
                    aggiornaElenco();
                    vista.mostraMessaggio("Prenotazione cancellata correttamente.");
                }
            } else {
                boolean confermato = vista.chiediConferma(
                        "Cancellare la prenotazione \"" + descrizione + "\"?");
                if (confermato) {
                    archivio.cancellaPrenotazione(selezionata);
                    aggiornaElenco();
                    vista.mostraMessaggio("Prenotazione cancellata correttamente.");
                }
            }
        } catch (ElementoNonTrovatoException e) {
            vista.mostraErrore("La prenotazione selezionata non è più presente in archivio.");
        } catch (DatiNonValidiException e) {
            vista.mostraErrore(e.getMessage());
        } catch (PersistenzaException e) {
            aggiornaElenco();
            vista.mostraErrore("Impossibile completare la cancellazione. Lo stato precedente è stato ripristinato.");
        }
    }

    private Prenotazione risolviConflitto(Prenotazione richiesta, Conflitto conflittoData, Prenotazione esclusa) {
        List<Prenotazione> alternative = archivio.calcolaAlternative(richiesta, conflittoData, esclusa);
        DialogoConflitto dialogo = new DialogoConflitto(conflittoData, alternative);
        return dialogo.mostra();
    }

    /**
     * @brief Gestisce la conferma di una serie dal callback del form (FI13.2, FI19.3).
     * @param[in] prima Prima occorrenza proposta.
     * @param[in] termine Data di termine della ricorrenza.
     * @return `true` dopo il salvataggio dell'intera serie. In caso di annullamento
     *         o errore restituisce `false` e il form conserva i dati inseriti.
     */
    private boolean onInserisciSerie(Prenotazione prima, LocalDate termine) {
        try {
            List<Prenotazione> occorrenze = new ArrayList<>(
                    archivio.getPrenotazioni().generaOccorrenze(prima, termine));
            List<Conflitto> conflitti = archivio.getPrenotazioni().conflittiSerie(occorrenze);

            if (!conflitti.isEmpty()) {
                formCorrente.mostraDateInConflitto(conflitti);

                for (Conflitto conflitto : conflitti) {
                    int indice = trovaIndicePerData(occorrenze, conflitto.getData());
                    Prenotazione scelta = risolviConflitto(occorrenze.get(indice), conflitto, null);
                    if (scelta == null) {
                        vista.mostraMessaggio("Serie non registrata.");
                        return false;
                    }
                    occorrenze.set(indice, scelta);
                }
            }

            archivio.inserisciSerie(occorrenze);
            aggiornaElenco();
            vista.mostraMessaggio("Serie registrata correttamente (" + occorrenze.size() + " prenotazioni).");
            return true;
        } catch (DatiNonValidiException e) {
            formCorrente.mostraErroreCampo(e.getCampo(), e.getMessage());
            return false;
        } catch (SovrapposizioneException e) {
            vista.mostraErrore("Sono ancora presenti conflitti nella serie. Verificare le date e riprovare.");
            return false;
        } catch (ElementoNonTrovatoException e) {
            vista.mostraErrore("L'aula o il docente selezionati non sono più presenti in archivio.");
            return false;
        } catch (PersistenzaException e) {
            aggiornaElenco();
            vista.mostraErrore("Impossibile salvare la serie. Lo stato precedente è stato ripristinato.");
            return false;
        }
    }

    private void apriFormInserimento(Aula aulaPrecompilata, LocalDate data, LocalTime inizio, LocalTime fine) {
        List<Aula> aule = archivio.getAule().getElenco();
        List<Docente> docenti = archivio.getDocenti().getElenco();
        if (aule.isEmpty() || docenti.isEmpty()) {
            vista.mostraErrore("Per inserire una prenotazione devono essere presenti almeno un'aula e un docente.");
            return;
        }

        FormPrenotazione form = new FormPrenotazione(aule, docenti);
        if (aulaPrecompilata != null) {
            form.precompilaDisponibilita(aulaPrecompilata, data, inizio, fine);
        }
        form.setOnConferma(() -> confermaInserimento(form));

        try {
            this.formCorrente = form;
            form.mostra();
        } finally {
            this.formCorrente = null;
        }
    }

    private boolean confermaInserimento(FormPrenotazione form) {
        if (form.isRicorrente()) {
            return onInserisciSerie(leggiPrenotazioneDaForm(form), form.getDataTermine());
        }
        return salvaConAlternative(form, null);
    }

    private boolean salvaConAlternative(FormPrenotazione form, Prenotazione originale) {
        Prenotazione candidata = leggiPrenotazioneDaForm(form);
        boolean inserimento = originale == null;

        while (true) {
            try {
                if (inserimento) {
                    archivio.inserisciPrenotazione(candidata);
                } else {
                    archivio.modificaPrenotazione(originale, candidata);
                }
                aggiornaElenco();
                vista.mostraMessaggio(inserimento
                        ? "Prenotazione registrata correttamente."
                        : "Prenotazione modificata correttamente.");
                return true;
            } catch (SovrapposizioneException e) {
                Prenotazione scelta = risolviConflitto(candidata, e.getConflitti().get(0), originale);
                if (scelta == null) {
                    if (inserimento) {
                        vista.mostraMessaggio("Prenotazione non registrata.");
                    }
                    return false;
                }
                candidata = scelta;
            } catch (DatiNonValidiException e) {
                form.mostraErroreCampo(e.getCampo(), e.getMessage());
                return false;
            } catch (ElementoNonTrovatoException e) {
                vista.mostraErrore("Elemento non trovato in archivio.");
                return false;
            } catch (PersistenzaException e) {
                aggiornaElenco();
                vista.mostraErrore("Impossibile salvare l'archivio su file. Le modifiche non sono state salvate.");
                return false;
            }
        }
    }

    private Prenotazione leggiPrenotazioneDaForm(FormPrenotazione form) {
        return new Prenotazione(
                form.getAula(),
                form.getDocente(),
                form.getTipo(),
                form.getDenominazione(),
                form.getPartecipanti(),
                form.getData(),
                form.getOraInizio(),
                form.getOraFine());
    }

    private Aula trovaAulaCorrispondente(List<Aula> aule, Aula target) {
        if (target == null) {
            return null;
        }
        for (Aula a : aule) {
            if (a.getCodice().equalsIgnoreCase(target.getCodice())) {
                return a;
            }
        }
        return null;
    }

    private Docente trovaDocenteCorrispondente(List<Docente> docenti, Docente target) {
        if (target == null) {
            return null;
        }
        for (Docente d : docenti) {
            if (d.getId().equals(target.getId())) {
                return d;
            }
        }
        return null;
    }

    private int trovaIndicePerData(List<Prenotazione> occorrenze, LocalDate data) {
        for (int i = 0; i < occorrenze.size(); i++) {
            if (data.equals(occorrenze.get(i).getData())) {
                return i;
            }
        }
        return -1;
    }

    private String formattaDescrizione(Prenotazione p) {
        return p.getDenominazione()
                + " (" + p.getAula().getCodice() + ", "
                + p.getData().format(FORMATO_DATA) + " "
                + p.getOraInizio() + "-" + p.getOraFine() + ")";
    }
}
