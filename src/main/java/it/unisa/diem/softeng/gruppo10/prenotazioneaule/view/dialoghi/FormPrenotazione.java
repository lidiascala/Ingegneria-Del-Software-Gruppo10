package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.dialoghi;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Aula;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Conflitto;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Docente;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Prenotazione;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.function.BooleanSupplier;

public class FormPrenotazione {

    public FormPrenotazione(List<Aula> aule, List<Docente> docenti) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public FormPrenotazione(List<Aula> aule, List<Docente> docenti, Prenotazione daModificare) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void precompilaDisponibilita(Aula aula, LocalDate data, LocalTime inizio, LocalTime fine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public boolean mostra() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void setOnConferma(BooleanSupplier verifica) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public Aula getAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public Docente getDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public TipoAttivita getTipo() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public String getDenominazione() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public int getPartecipanti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public LocalDate getData() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public LocalTime getOraInizio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public LocalTime getOraFine() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public boolean isRicorrente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public LocalDate getDataTermine() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void mostraDateInConflitto(List<Conflitto> conflitti) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void mostraErroreCampo(String campo, String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
