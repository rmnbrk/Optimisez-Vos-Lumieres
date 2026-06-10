package optimisez_vos_lumieres.Modele;

/**
 * Exception personnalisée pour les erreurs de format de fichier Lancée
 * lorsqu'un fichier ne respecte pas le format attendu pour les données de lieux
 *
 * @auteur : Romane ***
 */
public class FormatFichierException extends Exception {

    /**
     * Constructeur de l'exception avec message personnalise
     *
     * @param message Le message d'erreur décrivant le problème de format
     */
    public FormatFichierException(String message) {
        super(message);
    }

}
