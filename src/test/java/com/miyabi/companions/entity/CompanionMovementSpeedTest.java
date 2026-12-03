package com.miyabi.companions.entity;

import static org.junit.Assert.assertEquals;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.nbt.NBTTagCompound;

import org.junit.Test;

/**
 * Vitesse de déplacement du compagnon.
 *
 * <p>
 * Régression visée : le 2026-12-03, l'ordre « suivre » faisait foncer le compagnon (~21 blocs/s).
 * L'attribut {@code movementSpeed} était resté au défaut vanilla, qu'aucune classe de la hiérarchie
 * ne fixe et que chaque mob écrase.
 * </p>
 *
 * <p>
 * Ni physique ni monde ici : seul le point d'écriture de la valeur est vérifié, à la construction
 * et en fin de lecture NBT.
 * </p>
 */
public class CompanionMovementSpeedTest {

    /** Valeur retenue : ~5,4 blocs/s, entre la marche (~4,4) et le sprint (~5,7) du joueur. */
    private static final double COMPANION_SPEED = 0.35D;

    /** Défaut vanilla : ce que porte encore un compagnon enregistré avant le correctif. */
    private static final double OLD_SAVED_VALUE = SharedMonsterAttributes.movementSpeed.getDefaultValue();

    @Test
    public void movementSpeedIsTheCompanionValue() {
        assertEquals(COMPANION_SPEED, speedOf(new EntityCompanion(null)), 1.0E-6D);
    }

    /**
     * Simule un ancien enregistrement : la valeur sauvegardée est celle du défaut vanilla, et la
     * lecture NBT doit la remplacer.
     *
     * <p>
     * La restauration vanilla des attributs est inerte ici : elle est gardée par
     * {@code worldObj != null && !worldObj.isRemote}, or l'entité est construite sans monde. Ce test
     * prouve donc que la réapplication s'exécute en fin de lecture NBT, pas la restauration
     * elle-même, qui n'a lieu que sur le serveur.
     * </p>
     */
    @Test
    public void movementSpeedIsReappliedAfterNbtRead() {
        EntityCompanion companion = new EntityCompanion(null);
        companion.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(OLD_SAVED_VALUE);

        companion.readEntityFromNBT(new NBTTagCompound());

        assertEquals(COMPANION_SPEED, speedOf(companion), 1.0E-6D);
    }

    private static double speedOf(EntityCompanion companion) {
        return companion.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .getBaseValue();
    }
}
