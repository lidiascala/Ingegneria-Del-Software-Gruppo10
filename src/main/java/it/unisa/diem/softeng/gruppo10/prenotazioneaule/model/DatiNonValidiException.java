/**
 * @file DatiNonValidiException.java
 * @brief Eccezione di dominio lanciata quando i dati in ingresso violano i vincoli del SRS.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

/**
 * @class DatiNonValidiException
 * @brief Segnala che un campo o un parametro non rispetta le regole di validazione (`ED1`, `ED2`, `FI22`, `FI23`, `FI24`).
 */
public class DatiNonValidiException extends Exception {

    private String campo;

    /**
     * @brief Costruisce l'eccezione indicando il campo non valido e la motivazione in italiano (`NF9.2`).
     *
     * @param[in] campo Nome logico del campo o parametro non valido.
     * @param[in] motivo Messaggio descrittivo dell'errore di validazione.
     */
    public DatiNonValidiException(String campo, String motivo) {
        super(motivo);
        this.campo = campo;
    }

    /**
     * @brief Restituisce l'identificativo del campo associato all'errore.
     *
     * Utilizzato dalla vista per evidenziare l'errore accanto al controllo corrispondente (`IU3`, `IU8`, `IU21.2`).
     *
     * @return Il nome del campo non valido.
     */
    public String getCampo() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
