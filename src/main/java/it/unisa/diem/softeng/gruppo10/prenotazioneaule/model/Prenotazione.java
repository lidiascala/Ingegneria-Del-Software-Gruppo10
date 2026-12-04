/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

/**
 *
 * @author lilly
 */
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public class Prenotazione implements Comparable<Prenotazione> {

    private UUID id;
    private Aula aula;
    private Docente docente;
    private TipoAttivita tipo;
    private String denominazione;
    private int partecipanti;
    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private String idSerie;
    private LocalDate dataTermineSerie;

    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
                        int partecipanti, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    Prenotazione(UUID id, Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
                 int partecipanti, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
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

    public String getIdSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public LocalDate getDataTermineSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public LocalDateTime getInizio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public LocalDateTime getFine() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public boolean isOccorrenza() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public boolean isIniziata(LocalDateTime adesso) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public boolean siSovrapponeA(Prenotazione altra) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public Prenotazione conNuoviOrari(LocalDate data, LocalTime inizio, LocalTime fine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public Prenotazione conAula(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    void setSerie(String idSerie, LocalDate dataTermine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    @Override
    public int compareTo(Prenotazione altra) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public boolean isConclusa(LocalDateTime adesso) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public UUID getId() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
