package com.miyabi.companions.lifecycle;

/** Résultat d'une tentative de revendication. */
public enum ClaimResult {

    /** L'entité est la projection officielle du profil. */
    ACCEPTED,

    /** Une autre entité détient déjà la revendication. */
    DUPLICATE
}
