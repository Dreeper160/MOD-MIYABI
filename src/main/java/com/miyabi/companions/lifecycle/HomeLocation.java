package com.miyabi.companions.lifecycle;

/**
 * Coordonnées du foyer d'un profil, validées par le cycle de vie.
 *
 * <p>
 * Objet immuable volontairement minimal : il ne transporte ni dimension ni propriétaire, car
 * l'appelant les a déjà — {@link CompanionLifecycle#findHome(java.util.UUID, int)} ne renvoie un
 * foyer que pour la dimension demandée.
 * </p>
 */
public final class HomeLocation {

    private final int x;
    private final int y;
    private final int z;

    public HomeLocation(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getZ() {
        return this.z;
    }

    @Override
    public String toString() {
        return "HomeLocation{" + this.x + ", " + this.y + ", " + this.z + '}';
    }
}
