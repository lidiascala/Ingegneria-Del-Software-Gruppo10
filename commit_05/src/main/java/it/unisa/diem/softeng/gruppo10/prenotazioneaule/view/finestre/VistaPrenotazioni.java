package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Aula;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Docente;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Prenotazione;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class VistaPrenotazioni {

    public VistaPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void mostraPrenotazioni(List<Prenotazione> prenotazioni) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void mostraAuleDisponibili(List<Aula> aule) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void setElenchiFiltri(List<Aula> aule, List<Docente> docenti) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public Aula getFiltroAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public Docente getFiltroDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public LocalDate getDataRicerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public LocalTime getInizioRicerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public LocalTime getFineRicerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public Integer getCapienzaMinimaRicerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public Prenotazione getPrenotazioneSelezionata() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public Aula getAulaDisponibileSelezionata() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public boolean chiediConferma(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public SceltaCancellazione chiediTipoCancellazioneSerie(String messaggio, int totaleDaCancellare) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void mostraMessaggio(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void mostraErrore(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void setOnFiltra(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void setOnRimuoviFiltri(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void setOnCercaDisponibili(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void setOnPrenotaDaDisponibilita(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void setOnInserisci(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void setOnModifica(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void setOnCancella(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void ripristinaSelezione(UUID id) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void ripristinaFiltri(Aula aula, Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void mostraErroreCampo(String campo, String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
