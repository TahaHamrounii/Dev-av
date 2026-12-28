package com.sport.entrainement.training.domain.model;

/**
 * Value Object immuable representant la charge d'entrainement calculee.
 */
public record ChargeEntrainement(double score, String categorie) {
    public ChargeEntrainement {
        if (score < 0) {
            throw new IllegalArgumentException("Le score de charge ne peut pas etre negatif");
        }
        if (categorie == null || categorie.isBlank()) {
            throw new IllegalArgumentException("La categorie de charge est obligatoire");
        }
    }

    public static ChargeEntrainement depuisScore(double score) {
        double arrondi = Math.round(score * 10.0) / 10.0;
        String cat;
        if (arrondi < 250) {
            cat = "FAIBLE";
        } else if (arrondi < 500) {
            cat = "MODEREE";
        } else if (arrondi < 750) {
            cat = "ELEVEE";
        } else {
            cat = "TRES_ELEVEE";
        }
        return new ChargeEntrainement(arrondi, cat);
    }
}
