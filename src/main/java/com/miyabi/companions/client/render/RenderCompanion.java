package com.miyabi.companions.client.render;

import net.geckominecraft.client.renderer.GlStateManager;

import com.miyabi.companions.client.model.ModelCompanion;
import com.miyabi.companions.entity.EntityCompanion;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

/**
 * Rendu du compagnon : {@link GeoEntityRenderer} avec le modèle GeckoLib (placeholder pour l'instant).
 *
 * <p>
 * Le renderer GeckoLib remplace {@code RenderLiving} : il lit la géométrie, la texture et les animations
 * via {@link ModelCompanion}, puis laisse le moteur appliquer les os. Il n'utilise pas
 * {@code preRenderCallback} (il redéfinit entièrement {@code doRender}) ; l'échelle est donc appliquée
 * dans {@link #renderEarly}, appelé par {@code IGeoRenderer.render} juste avant le tracé des os.
 * </p>
 *
 * <p>
 * Classe strictement cliente : elle n'est référencée que par {@code ClientProxy}, lui-même chargé par
 * {@code @SidedProxy} côté client uniquement.
 * </p>
 */
@SideOnly(Side.CLIENT)
public class RenderCompanion extends GeoEntityRenderer<EntityCompanion> {

    /**
     * Échelle appliquée au modèle : 20 unités × 0,75 = 15 unités = 0,9375 bloc.
     *
     * <p>
     * Cette valeur est identique à celle de l'ancien rendu Java et reste cohérente avec la hitbox fixée
     * dans le constructeur de {@link EntityCompanion} (0,5 × 0,9375). Un futur modèle plus grand devra
     * ajuster les deux ensemble.
     * </p>
     */
    private static final float MODEL_SCALE = 0.75F;

    /** Taille de l'ombre au sol, en blocs (l'ancien rendu utilisait 0,35). */
    private static final float SHADOW_SIZE = 0.35F;

    public RenderCompanion() {
        super(new ModelCompanion());
        this.shadowSize = SHADOW_SIZE;
    }

    /**
     * Applique l'échelle du modèle, dans la matrice déjà poussée par le rendu GeckoLib.
     *
     * <p>
     * La méthode est appelée à chaque frame, juste avant le tracé : la mise à l'échelle vaut donc pour
     * tous les os. On passe par le {@code GlStateManager} fourni par GeckoLib (copie interne du paquet
     * {@code net.geckominecraft}) pour rester dans le même état de matrices que le moteur.
     * </p>
     */
    @Override
    public void renderEarly(GeoModel model, EntityCompanion animatable, float ticks, float red, float green, float blue,
        float partialTicks) {
        GlStateManager.scale(MODEL_SCALE, MODEL_SCALE, MODEL_SCALE);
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
