package com.miyabi.companions.client.render;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.miyabi.companions.client.model.ModelCompanion;
import com.miyabi.companions.entity.EntityCompanion;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Rendu du compagnon : {@link RenderLiving} avec le modèle placeholder et une échelle réduite.
 *
 * <p>
 * Classe strictement cliente : elle n'est référencée que par {@code ClientProxy}, lui-même
 * chargé par {@code @SidedProxy} côté client uniquement.
 * </p>
 */
@SideOnly(Side.CLIENT)
public class RenderCompanion extends RenderLiving {

    /** Texture du compagnon (64 × 32), à créer dans les ressources du mod. */
    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "miyabicompanions",
        "textures/entity/companion.png");

    /** Échelle appliquée au modèle : 20 unités × 0,75 = 15 unités = 0,9375 bloc. */
    private static final float MODEL_SCALE = 0.75F;

    public RenderCompanion() {
        super(new ModelCompanion(), 0.35F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTickTime) {
        GL11.glScalef(MODEL_SCALE, MODEL_SCALE, MODEL_SCALE);
    }

    /**
     * Associe ce rendu à {@link EntityCompanion}.
     *
     * <p>
     * À appeler depuis {@code ClientProxy.preInit} : enregistrer depuis une classe commune
     * chargerait du code client sur un serveur dédié.
     * </p>
     */
    public static void register() {
        RenderingRegistry.registerEntityRenderingHandler(EntityCompanion.class, new RenderCompanion());
    }
}
