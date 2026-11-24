package fr.hotline.i5;

/**
 * Brouillon de demande conserve en session HTTP entre le formulaire
 * de demande et le formulaire d'inscription.
 */
public record Draft(String email, String sujet, String description) {
}
