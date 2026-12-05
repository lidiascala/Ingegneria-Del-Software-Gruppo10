package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.util.List;

public class CalcolatoreAlternative {

    private GestoreAule aule;
    private GestorePrenotazioni prenotazioni;
    private Configurazione configurazione;

    public CalcolatoreAlternative(GestoreAule aule, GestorePrenotazioni prenotazioni, Configurazione configurazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Prenotazione> calcola(Prenotazione richiesta, Conflitto conflittoData, Prenotazione esclusa) {
        throw new UnsupportedOperationException("Da implementare");
    }

    private Prenotazione aulaAlternativa(Prenotazione richiesta, Prenotazione esclusa) {
        throw new UnsupportedOperationException("Da implementare");
    }

    private Prenotazione fasciaAlternativa(Prenotazione richiesta, Prenotazione esclusa) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
