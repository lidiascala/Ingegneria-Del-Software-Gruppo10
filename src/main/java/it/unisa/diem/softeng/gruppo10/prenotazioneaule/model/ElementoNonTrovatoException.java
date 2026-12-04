/**
 * @file ElementoNonTrovatoException.java
 * @brief Eccezione lanciata quando un'entita richiesta non esiste in archivio.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

/**
 * @class ElementoNonTrovatoException
 * @brief Segnala che la ricerca, modifica o rimozione riguarda un'aula, un docente o una prenotazione assente.
 */
public class ElementoNonTrovatoException extends Exception {

    /**
     * @brief Costruisce l'eccezione indicando la chiave o descrizione dell'elemento mancante.
     *
     * @param[in] chiave Identificativo o descrizione dell'elemento non trovato in archivio.
     */
    public ElementoNonTrovatoException(String chiave) {
        super(chiave);
    }
}

