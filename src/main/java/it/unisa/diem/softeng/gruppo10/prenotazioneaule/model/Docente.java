package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.util.UUID;

public class Docente implements Comparable<Docente> {

    private UUID id;
    private String email;
    private String nome;
    private String cognome;

    public Docente(String email, String nome, String cognome) {
        throw new UnsupportedOperationException("Da implementare");
    }

    Docente(UUID id, String email, String nome, String cognome) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public String getEmail() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public String getNome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public String getCognome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    void setEmail(String email) {
        throw new UnsupportedOperationException("Da implementare");
    }

    void setNome(String nome) {
        throw new UnsupportedOperationException("Da implementare");
    }

    void setCognome(String cognome) {
        throw new UnsupportedOperationException("Da implementare");
    }

    @Override
    public int compareTo(Docente altro) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public UUID getId() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
