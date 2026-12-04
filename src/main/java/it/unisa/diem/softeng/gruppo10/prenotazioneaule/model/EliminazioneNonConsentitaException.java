/**
 * @file EliminazioneNonConsentitaException.java
 * @brief Eccezione lanciata quando un'eliminazione e bloccata da prenotazioni attive.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

/**
 * @class EliminazioneNonConsentitaException
 * @brief Segnala il rifiuto dell'eliminazione di un'aula (`FI3`) o di un docente (`FI8`) con prenotazioni in corso o future.
 */
public class EliminazioneNonConsentitaException extends Exception {

    private int numeroPrenotazioni;

    /**
     * @brief Costruisce l'eccezione specificando quante prenotazioni impediscono l'eliminazione.
     *
     * @param[in] numeroPrenotazioni Numero di prenotazioni in corso o future associate all'elemento (`>= 1`).
     */
    public EliminazioneNonConsentitaException(int numeroPrenotazioni) {
        super("Eliminazione non consentita: presenti prenotazioni in corso o future");
        this.numeroPrenotazioni = numeroPrenotazioni;
    }

    /**
     * @brief Restituisce il numero di prenotazioni che bloccano l'eliminazione (`FI3`, `FI8`).
     *
     * @return Conteggio delle prenotazioni in corso o future associate.
     */
    public int getNumeroPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
