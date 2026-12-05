package com.miyabi.companions.network;

import java.util.UUID;

/**
 * Destination de l'identité serveur du propriétaire, reçue côté client.
 *
 * <p>
 * Même motif d'inversion de dépendance que {@link AckSink} : le handler de
 * {@link MessageOwnerIdentity} vit dans le code <b>commun</b> et ne référence aucune classe
 * cliente. Le client installe son implémentation au démarrage ({@code ClientProxy}) ; un serveur
 * dédié garde l'implémentation par défaut, qui se contente de journaliser.
 * </p>
 *
 * <p>
 * Pourquoi ce paquet : le serveur identifie un joueur par l'UUID de son {@code GameProfile}. En
 * mode hors-ligne ({@code online-mode=false}), cet UUID est dérivé du pseudo
 * ({@code OfflinePlayer:<nom>}), alors que le client utilise celui de sa session. Les deux ne
 * coïncident pas, et le client ne peut pas les déduire : aucun paquet de 1.7.10 ne transporte
 * l'UUID d'un joueur. Le serveur doit donc le lui dire (addendum A16).
 * </p>
 */
public interface OwnerIdentitySink {

    /**
     * Appelé sur le thread de jeu du client, à la réception de l'identité serveur.
     *
     * @param ownerUuid UUID du joueur tel que le serveur le voit ; jamais {@code null}
     */
    void onOwnerIdentity(UUID ownerUuid);
}
