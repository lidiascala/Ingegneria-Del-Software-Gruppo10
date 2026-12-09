/**
 * @file Docente.java
 * @brief Entita di dominio che rappresenta un docente universitario.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.io.Serializable;
import java.util.UUID;

/**
 * @class Docente
 * @brief Rappresenta un docente registrato in archivio.
 *
 * Possiede un identificatore interno immutabile `id` di tipo `UUID` che consente
 * di preservare il legame con le prenotazioni anche in caso di modifica dell'e-mail (`FI7`),
 * ed e ordinabile alfabeticamente per cognome e nome (`FI9`).
 * Implementa `Serializable` per consentire la persistenza binaria dell'archivio (`ED4`).
 *
 * @invariant `id != null`
 * @invariant `email != null && !email.trim().isEmpty()`
 * @invariant `nome != null && !nome.trim().isEmpty()`
 * @invariant `cognome != null && !cognome.trim().isEmpty()`
 */
public class Docente implements Comparable<Docente>, Serializable {

    private static final long serialVersionUID = 1L;
    
    private UUID id;
    private String email;
    private String nome;
    private String cognome;

    /**
     * @brief Costruisce un nuovo `Docente` generando automaticamente un `UUID` univoco.
     *
     * @param[in] email Indirizzo e-mail istituzionale univoco (`ED2.1`).
     * @param[in] nome Nome del docente (`ED2.3`).
     * @param[in] cognome Cognome del docente (`ED2.2`).
     *
     * @pre `email`, `nome` e `cognome` non nulli e non vuoti.
     * @post Viene assegnato un `UUID` univoco non nullo e i campi anagrafici sono inizializzati.
     */
    public Docente(String email, String nome, String cognome) {
        this.email=email;
        this.nome=nome;
        this.cognome=cognome;
        this.id=UUID.randomUUID();
    }

    /**
     * @brief Costruttore package-private per ricostruire o clonare un `Docente` preservandone l'`id`.
     *
     * Utilizzato dal meccanismo di snapshot/rollback (`copiaProfonda()`); in caricamento la deserializzazione ripristina direttamente l'`id`.
     *
     * @param[in] id Identificatore univoco gia assegnato al docente.
     * @param[in] email Indirizzo e-mail istituzionale.
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     */
    Docente(UUID id, String email, String nome, String cognome) {
        this.id=id;
        this.email=email;
        this.nome=nome;
        this.cognome=cognome;
    }

    /**
     * @brief Restituisce l'e-mail istituzionale del docente.
     *
     * @return La stringa contenente l'indirizzo e-mail.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Restituisce il nome del docente.
     *
     * @return Il nome del docente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     *
     * @return Il cognome del docente.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Aggiorna l'indirizzo e-mail del docente (accesso package-private riservato a `GestoreDocenti`).
     *
     * @param[in] email Nuova e-mail istituzionale valida.
     */
    void setEmail(String email) {
        this.email=email;
    }

    /**
     * @brief Aggiorna il nome del docente (accesso package-private riservato a `GestoreDocenti`).
     *
     * @param[in] nome Nuovo nome del docente.
     */
    void setNome(String nome) {
        this.nome=nome;
    }

    /**
     * @brief Aggiorna il cognome del docente (accesso package-private riservato a `GestoreDocenti`).
     *
     * @param[in] cognome Nuovo cognome del docente.
     */
    void setCognome(String cognome) {
        this.cognome=cognome;
    }

    /**
     * @brief Confronta due docenti per cognome, a parita di cognome per nome e, a parita di entrambi, per e-mail (`FI9`).
     *
     * Il confronto e case-insensitive.
     *
     * @param[in] altro Altro docente da confrontare.
     * @return Valore negativo, zero o positivo in base all'ordinamento alfabetico.
     * @pre `altro != null`
     */
    @Override
    public int compareTo(Docente altro) {
        
        int cmp = cognome.compareToIgnoreCase(altro.getCognome());
        if (cmp != 0) {
            return cmp;
        }
        cmp = nome.compareToIgnoreCase(altro.getNome());
        if (cmp != 0) {
            return cmp;
        }
        return email.compareToIgnoreCase(altro.getEmail());
    
        
    }

    /**
     * @brief Restituisce l'identificatore univoco immutabile del docente.
     *
     * @return L'`UUID` associato al docente.
     */
    public UUID getId() {
        return id;
    }
}
    