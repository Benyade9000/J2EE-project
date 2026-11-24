package fr.hotline.i1;

public final class Validation {

    private Validation() {
    }

    public static String required(String value, String label) {
        return value == null || value.isBlank() ? "Le champ « " + label + " » est obligatoire." : null;
    }

    public static String email(String value) {
        if (value == null || value.isBlank()) {
            return "L'adresse e-mail est obligatoire.";
        }
        String trimmed = value.trim();
        if (!trimmed.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return "L'adresse e-mail n'est pas valide.";
        }
        if (trimmed.length() > 255) {
            return "L'adresse e-mail est trop longue.";
        }
        return null;
    }

    public static String phone(String value) {
        if (value == null || value.isBlank()) {
            return "Le telephone est obligatoire.";
        }
        if (!value.trim().matches("^[0-9+().\\- ]{6,30}$")) {
            return "Le telephone doit contenir uniquement des chiffres, espaces, +, -, ( ou ).";
        }
        return null;
    }

    public static String name(String value, String label) {
        if (value == null || value.isBlank()) {
            return "Le champ « " + label + " » est obligatoire.";
        }
        if (!value.trim().matches("^[\\p{L}][\\p{L} '\\-]{1,99}$")) {
            return "Le champ « " + label + " » doit etre alphabetique.";
        }
        return null;
    }

    public static String max(String value, int max, String label) {
        return value != null && value.length() > max
                ? "Le champ « " + label + " » depasse " + max + " caracteres."
                : null;
    }
}
