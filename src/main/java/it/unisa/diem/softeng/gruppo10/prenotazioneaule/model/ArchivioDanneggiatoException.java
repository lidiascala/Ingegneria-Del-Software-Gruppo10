/**
 * @file ArchivioDanneggiatoException.java
 * @brief Eccezione specifica per file di archivio esistente ma corrotto o illeggibile.
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

/**
 * @class ArchivioDanneggiatoException
 * @brief Distingue il caso di file corrotto all'avvio (`FI26.2`) dagli altri errori di persistenza.
 */
public class ArchivioDanneggiatoException extends PersistenzaException {

    /**
     * @brief Costruisce l'eccezione indicando il problema di formato o integrita del file.
     *
     * @param[in] messaggio Descrizione del danno rilevato sul file di archivio.
     * @param[in] causa Eccezione originale generata durante il parsing o la lettura.
     */
    public ArchivioDanneggiatoException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
