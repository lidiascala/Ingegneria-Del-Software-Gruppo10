package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

public class Aula implements Comparable<Aula> {

    private String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;

    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public String getCodice() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public String getNome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public String getEdificio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public int getPiano() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public int getCapienza() {
        throw new UnsupportedOperationException("Da implementare");
    }

    void setNome(String nome) {
        throw new UnsupportedOperationException("Da implementare");
    }

    void setEdificio(String edificio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    void setPiano(int piano) {
        throw new UnsupportedOperationException("Da implementare");
    }

    void setCapienza(int capienza) {
        throw new UnsupportedOperationException("Da implementare");
    }

    @Override
    public int compareTo(Aula altra) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
