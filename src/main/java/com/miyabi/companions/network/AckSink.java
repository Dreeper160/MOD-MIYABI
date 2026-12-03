package com.miyabi.companions.network;

import java.util.UUID;

/**
 * Destination des acquittements reçus côté client.
 *
 * <p>
 * Cette interface existe pour une raison d'architecture : le handler de {@link MessageAck} vit dans
 * le code <b>commun</b> et ne doit référencer aucune classe cliente. Le client installe son
 * implémentation au démarrage ({@code ClientProxy}), un serveur dédié garde l'implémentation par
 * défaut, qui se contente de journaliser.
 * </p>
 *
 * <p>
 * C'est le patron « inversion de dépendance » : le module bas niveau (réseau) définit le contrat,
 * le module haut niveau (interface) fournit l'implémentation. En C, l'équivalent serait un pointeur
 * de fonction assigné au démarrage.
 * </p>
 */
public interface AckSink {

    /**
     * Appelé sur le thread de jeu du client, une fois par ordre acquitté.
     *
     * @param profileUuid compagnon concerné
     * @param commandId   identifiant du type d'ordre envoyé
     * @param code        résultat décidé par le serveur
     */
    void onAck(UUID profileUuid, byte commandId, AckCode code);
}
