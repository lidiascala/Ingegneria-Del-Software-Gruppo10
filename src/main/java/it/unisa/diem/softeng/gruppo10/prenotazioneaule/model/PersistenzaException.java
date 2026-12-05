/**
 * @file PersistenzaException.java
 * @brief Eccezione generica per errori di lettura o scrittura dell'archivio persistente.
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

/**
 * @class PersistenzaException
 * @brief Segnala un errore di I/O durante le operazioni di persistenza (`FI26`).
 */
public class PersistenzaException extends Exception {

    /**
     * @brief Costruisce l'eccezione con messaggio descrittivo e causa originaria.
     *
     * @param[in] messaggio Descrizione leggibile dell'errore di persistenza (`NF9.2`).
     * @param[in] causa Eccezione sottostante che ha provocato il fallimento (puo essere `null`).
     */
    public PersistenzaException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
